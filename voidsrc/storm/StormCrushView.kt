package com.engineerclient.storm

import com.engineerclient.EngineerClient.mc
import com.adm.events.RenderExtractEvent
import com.adm.utils.Color
import com.adm.utils.Color.Companion.withAlpha
import com.engineerclient.render.overlay.OverlayLayer
import com.engineerclient.render.overlay.OverlayOwner
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.core.BlockPos
import net.minecraft.world.entity.boss.wither.WitherBoss
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3

// Highlights > Show Crush Info: from Storm's lightning, at each 20t crush check with Storm within RANGE of a pillar, the pillar square for a
// few s, green once the check had him under the pad (a crush would land; StormCrush's rule from recorded runs).
// pos = last server-sent (positionCodec.base); drawn wither trails it by the 3t the game takes to slide him
class StormCrushView {

    // server tick each pillar last stepped down
    private val lastStep = HashMap<StormCrush.Pillar, Int>()

    private class Snapshot(val verdict: StormCrush.Verdict, val bottom: Int?, val at: Long)
    private val snapshots = ArrayList<Snapshot>()
    // retained crush boxes (World Overlays): content-keyed; static while shown, per-frame only during each snapshot's last-second fade
    // (the volatile-streak rule draws those frames on the per-frame path)
    private val layer = OverlayLayer(OverlayOwner.STORM_CRUSH, "crush")

    fun reset() { lastStep.clear(); snapshots.clear(); bottoms.clear() }

    fun inArena(): Boolean = mc.player?.let { ARENA.contains(it.position()) } == true

    fun onStep(pillar: StormCrush.Pillar, tick: Int) { lastStep[pillar] = tick }

    // now = server tick; -> verdict + whether pillar was lowered (armed), or null
    fun check(now: Int): Pair<StormCrush.Verdict, Boolean>? {
        val r = read() ?: return null
        val armed = StormCrush.armed(lastStep[r.verdict.pillar], now)
        snapshots += Snapshot(r.verdict, r.bottom, System.currentTimeMillis())
        return r.verdict to armed
    }

    fun RenderExtractEvent.render(seconds: Int) {
        if (snapshots.isEmpty()) return
        val now = System.currentTimeMillis()
        val life = seconds * 1000L
        snapshots.removeIf { now - it.at > life }
        if (!inArena()) return
        layer.drawContent(this) { batch ->
            // newest check per pillar only: older snapshots of the same pillar would draw a second square at an older height
            var seen = 0
            for (i in snapshots.indices.reversed()) {
                val s = snapshots[i]
                // Pillar square, green once the crush would land on Storm (he is under the pad): the go signal.
                if (!s.verdict.inside || s.bottom == null) continue
                val bit = 1 shl StormCrush.PILLARS.indexOf(s.verdict.pillar)
                if (seen and bit != 0) continue
                seen = seen or bit
                val fade = ((life - (now - s.at)) / 1000f).coerceIn(0f, 1f)
                val p = s.verdict.pillar
                val y = s.bottom.toDouble()
                batch.outline(
                    p.minX.toDouble(), y, p.minZ.toDouble(), (p.minX + StormCrush.PILLAR).toDouble(), y + 0.02, (p.minZ + StormCrush.PILLAR).toDouble(),
                    GO.withAlpha(0.85f * fade).rgba, depth = false,
                )
            }
        }
    }

    // Round bottom layer of the pillar Storm is under: the face that comes down on him.
    private val bottoms = HashMap<StormCrush.Pillar, Pair<Int?, Long>>()

    fun RenderExtractEvent.renderCrushLine(color: Color) {
        if (com.engineerclient.dungeon.F7Boss.stormAt == null || com.engineerclient.dungeon.F7Boss.goldorAt != null
            || com.engineerclient.dungeon.F7Boss.ended) return
        val level = mc.level ?: return
        val at = read()?.at ?: return
        val pillar = StormCrush.PILLARS.firstOrNull {
            at.x >= it.minX && at.x < it.minX + StormCrush.PILLAR && at.z >= it.minZ && at.z < it.minZ + StormCrush.PILLAR
        } ?: return
        val now = System.currentTimeMillis()
        val cached = bottoms[pillar]
        val bottom: Int = if (cached != null && cached.first != null && now - cached.second < 250) cached.first!!
            else bottomOf(level, pillar)?.also { bottoms[pillar] = it to now } ?: return
        // The face is at or below his head: the crush is there (or already happened), the line has nothing left to warn about.
        if (StormCrush.headAbove(at.y, bottom) >= 0) return
        val rgba = color.rgba
        layer.drawContent(this) { batch ->
            val y = bottom.toDouble()
            for (dx in -3..3) for (dz in -3..3) {
                // Rounded 7x7 pillar cross-section.
                if (dx * dx + dz * dz > 12.25) continue
                val x = (pillar.minX + 3 + dx).toDouble()
                val z = (pillar.minZ + 3 + dz).toDouble()
                batch.filled(x, y - 0.05, z, x + 1, y + 0.02, z + 1, rgba, depth = false)
            }
        }
    }

    class Reading(val verdict: StormCrush.Verdict, val bottom: Int?, val at: Vec3)

    companion object {
        const val RANGE = 5.0

        // the pillar square's colour once a crush would land
        private val GO = Color(85, 255, 85)

        // boss rooms stack vertically; Storm's floor y 150-215
        private val ARENA = AABB(0.0, 150.0, 0.0, 140.0, 215.0, 145.0)

        // Storm as the crush check sees him, when within RANGE of a pillar; also Tick Timers' Storm Stuck
        fun read(): Reading? {
            val level = mc.level ?: return null
            val storm = level.entitiesForRendering().filterIsInstance<WitherBoss>()
                .filter { it.isAlive && ARENA.contains(it.position()) && com.engineerclient.misc.Witherborn.isBoss(it) }
                .minByOrNull { it.distanceToSqr(70.0, 180.0, 53.0) } ?: return null
            val at = storm.positionCodec.base.takeIf { it != Vec3.ZERO } ?: storm.position()
            val pillar = StormCrush.nearest(at.x, at.z)
            if (StormCrush.distance(pillar, at.x, at.z) > RANGE) return null
            val bottom = bottomOf(level, pillar)
            return Reading(StormCrush.judge(pillar, at.x, at.y, at.z, bottom), bottom, at)
        }

        // pillar's lowest block: down piston column from top to first air
        private fun bottomOf(level: ClientLevel, p: StormCrush.Pillar): Int? {
            val pos = BlockPos.MutableBlockPos(p.columnX, StormCrush.TOP, p.columnZ)
            if (level.getBlockState(pos).isAir) return null
            var y = StormCrush.TOP
            while (y > StormCrush.FLOOR && !level.getBlockState(pos.setY(y - 1)).isAir) y--
            return y
        }
    }
}
