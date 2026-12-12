package com.gloam.modules.dungeons

import com.gloam.*
import com.gloam.hud.*
import com.gloam.hud.Draw.*
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics

class BossBar : Module("Boss Bar", Category.DUNGEONS, "Custom boss bar for Storm and Necron fights.", true) {

    override val hasHUD: Boolean get() = true
    private val _hud by lazy {
        HUDSetting(
            name = "Boss Bar",
            description = "Custom boss bar for boss fights.",
            draw = ::drawHUD,
            element = HUDElement(x = 100, y = 50, scale = 1.0f)
        )
    }
    override val hud: HUDSetting? get() = _hud

    private var bossName = ""
    private var bossHealth = 100.0
    private var bossMaxHealth = 100.0
    private var inBossFight = false

    init {
        HUDRenderer.register(_hud)

        ClientTickEvents.END_CLIENT_TICK.register { mc ->
            if (!enabled) return@register
            val player = mc.player ?: return@register
            // Detect boss fights - check for nearby bosses
            val bosses = mc.level.getEntitiesOfType(net.minecraft.world.entity.boss.wither.WitherBoss::class.java,
                player.getBoundingBox().inflate(64))
            inBossFight = bosses.isNotEmpty()
            if (inBossFight && bosses.isNotEmpty()) {
                val boss = bosses[0]
                bossName = boss.getName().getString()
                bossHealth = boss.health
                bossMaxHealth = boss.getMaxHealth()
            }
        }
    }

    private fun drawHUD(g: GuiGraphics, example: Boolean): Pair<Int, Int> {
        val font = Minecraft.getInstance().textRenderer
        val barW = 200
        val barH = 12

        if (example) {
            drawFill(g, 0, 0, barW + 4, barH + 4, 0x40000000)
            drawOutline(g, 0, 0, barW + 4, barH + 4, 0xFFFFFFFF, 1f)
            drawText(g, font, "Boss Bar", 2, 2, 0xFFFFFF)
            drawFill(g, 2, barH + 2, 2 + barW.toInt(), barH + 4, 0xFF0000)
            return Pair(barW + 4, barH + 4)
        }

        if (!_hud.element.visible || !inBossFight) return Pair(0, 0)

        val healthPercent = (bossHealth / bossMaxHealth).coerceIn(0f, 1f)
        val healthW = (barW * healthPercent).toInt()

        // Background
        drawFill(g, 0, 0, barW + 4, barH + 4, 0x80000000)
        drawOutline(g, 0, 0, barW + 4, barH + 4, 0xFFFFFFFF, 1f)

        // Boss name
        drawText(g, font, bossName, 2, 1, 0xFFFFFF)

        // Health bar
        drawFill(g, 2, barH + 1, 2 + healthW, barH + 3, if (healthPercent > 0.5) 0xFF00FF00 else 0xFFFF0000)
        drawOutline(g, 2, barH + 1, 2 + barW, barH + 3, 0xFF000000, 1f)

        return Pair(barW + 4, barH + 4)
    }

    override fun onEnable() {
        _hud.enabled = true
    }

    override fun onDisable() {
        _hud.enabled = false
    }
}
