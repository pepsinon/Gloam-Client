package com.adm.features.impl.dungeon

import com.adm.clickgui.settings.RenderableSetting.Companion.withDependency
import com.adm.clickgui.settings.impl.BooleanSetting
import com.adm.clickgui.settings.impl.ColorSetting
import com.adm.clickgui.settings.impl.NumberSetting
import com.adm.events.LevelEvent
import com.adm.events.RenderExtractEvent
import com.adm.events.core.on
import com.adm.features.Module
import com.adm.utils.Color
import com.adm.utils.NameMemo
import com.adm.utils.hexText
import com.adm.utils.render.BoxBatch
import com.adm.utils.render.drawText
import com.adm.utils.renderBoundingBox
import com.adm.utils.renderPos
import com.adm.utils.skyblock.dungeon.DungeonClass
import com.adm.utils.skyblock.dungeon.DungeonPlayer
import com.adm.utils.skyblock.dungeon.DungeonUtils
import net.minecraft.util.FormattedCharSequence
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.decoration.ArmorStand
import net.minecraft.world.entity.player.Player
import java.util.IdentityHashMap

object Highlight : Module(
    name = "Highlights",
    description = "Gloam's mob highlight: starred mobs, tanks, minibosses, Fels, Shadow Assassins, bats and withers, plus teammates."
) {
    private val hideNonNames by BooleanSetting("Hide non-starred names", true, desc = "Hides names of entities that are not starred.")

    // Storm's crush hitbox, moved here from Sub Splits (it is a highlight, not a split).
    val showCrushInfo by BooleanSetting("Show Crush Info", true, desc = "Storm's crush hitbox: from his lightning on, at every 20-tick crush check with him within 5 blocks of a pillar, where the check had him - green if he was inside that pillar's crush zone, red if not, and by how much - and each check in the Storm sub split.")
    val crushHitboxSeconds by NumberSetting("Hitbox Seconds", 5, 1..10, 1, desc = "How long each check's hitbox stays up.", unit = "s").withDependency { showCrushInfo }
    val crushHitboxMargins by BooleanSetting("Hitbox Margins", true, desc = "Over each hitbox, how far in or out of the zone sideways, and how far his head was above or below the pillar's bottom.").withDependency { showCrushInfo }
    val crushPillarOutline by BooleanSetting("Pillar Outline", true, desc = "The square the hitbox has to fit inside, at the height of the pillar's bottom, with each hitbox.").withDependency { showCrushInfo }
    val crushInsideColor by ColorSetting("Inside Color", Color(85, 255, 85, 0.25f), true, desc = "Hitbox colour when the check had him inside the zone.").withDependency { showCrushInfo }
    val crushOutsideColor by ColorSetting("Outside Color", Color(255, 85, 85, 0.25f), true, desc = "Hitbox colour when the check had him outside it.").withDependency { showCrushInfo }

    private val teammateBox by BooleanSetting("Teammate Highlight", false, desc = "Outlines dungeon teammates in their class colour, through walls.")
    private val teammateName by BooleanSetting("Teammate Class Name", false, desc = "Shows each teammate's name and class letter above them, through walls.")

    // Minibosses kept even unstarred. Blood mob names share none of these words.
    private val clearMobNames = arrayOf(
        "Lurker", "Dreadlord", "Souleater", "Zombie", "Skeleton", "Skeletor", "Sniper", "Super Archer", "Spider", "Fels",
        "Withermancer",
    )
    private val starredTag = Regex("^.*✯ .*\\d{1,3}(?:,\\d{3})*(?:\\.\\d+)?.?❤$")
    private val plainMobTag = NameMemo({ name ->
        val s = name.string
        clearMobNames.any { it in s } && !starredTag.matches(s)
    }, 1024)

    @JvmStatic
    fun hidesNonStarred(): Boolean = enabled && hideNonNames

    // Hide, don't remove: tag may gain ✯ later; mob highlight finds mobs by tag.
    @JvmStatic
    fun hidesTag(entity: Entity): Boolean {
        if (enabled && com.engineerclient.misc.HighlightLook.hidesTag(entity)) return true
        if (!enabled || !hideNonNames || entity !is ArmorStand || !entity.isInvisible || !DungeonUtils.inClear) return false
        val name = entity.customName ?: return false
        return plainMobTag[entity, name]
    }

    @JvmStatic
    fun hidesTeammateName(entity: Entity): Boolean {
        if (!enabled || !teammateName || entity !is Player || !DungeonUtils.inDungeons || entity === mc.player) return false
        val name = entity.gameProfile.name
        val mates = DungeonUtils.dungeonTeammates
        for (i in mates.indices) {
            val mate = mates[i]
            if (mate.clazz != DungeonClass.EMPTY && mate.name == name) return true
        }
        return false
    }

    private fun entityOf(mate: DungeonPlayer, level: ClientLevel): Player? {
        mate.entity?.let { if (!it.isRemoved) return it }
        val players = level.players()
        for (i in players.indices) if (players[i].gameProfile.name == mate.name) return players[i]
        return null
    }

    private class Label(val clazz: DungeonClass, val hex: String, val text: FormattedCharSequence)
    private val labels = IdentityHashMap<DungeonPlayer, Label>()

    private fun labelOf(mate: DungeonPlayer): FormattedCharSequence {
        val clazz = mate.clazz
        val hex = clazz.hexCode
        labels[mate]?.let { if (it.clazz == clazz && it.hex === hex) return it.text }
        if (labels.size > 32) labels.clear()
        val text = hexText("$hex${mate.name} §e[${clazz.name[0]}]").visualOrderText
        labels[mate] = Label(clazz, hex, text)
        return text
    }

    private val outlines = BoxBatch()
    // teammate boxes follow players every frame: instanced (World Overlays)
    private val dynamic = com.engineerclient.render.overlay.OverlayDynamic(com.engineerclient.render.overlay.OverlayOwner.TEAMMATE_BOX, "teammates")

    init {
        on<RenderExtractEvent>(gate = com.adm.events.core.GateState.DUNGEON) { // gate: returns at once unless inDungeons
            if ((!teammateBox && !teammateName) || !DungeonUtils.inDungeons) return@on
            val level = mc.level ?: return@on
            val self = mc.player?.gameProfile?.name ?: return@on
            val mates = DungeonUtils.dungeonTeammates
            val eye = mc.gameRenderer.mainCamera().position()
            outlines.clear()
            for (i in mates.indices) {
                val mate = mates[i]
                if (mate.clazz == DungeonClass.EMPTY || mate.name == self) continue
                val p = entityOf(mate, level) ?: continue
                if (teammateBox) outlines.outline(p.renderBoundingBox, mate.clazz.color, depth = false)
                if (teammateName) {
                    val pos = p.renderPos
                    // Grows w/ distance: far label stays readable.
                    val scale = maxOf(2f, (eye.distanceTo(pos) * 0.12).toFloat())
                    drawText(labelOf(mate), pos.add(0.0, 2.75, 0.0), scale, false)
                }
            }
            dynamic.draw(this, outlines)
        }
        on<LevelEvent.Load> { labels.clear(); plainMobTag.clear() }
    }
}
