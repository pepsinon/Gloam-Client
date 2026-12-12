package com.gloam.modules.performance

import com.gloam.*
import com.gloam.hud.*
import com.gloam.hud.Draw.*
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics

class FPSTPSPingHUD : Module("FPS/TPS/Ping HUD", Category.PERFORMANCE, "Shows FPS, TPS, and ping on screen.", true) {

    // Cached values - updated once per tick
    private var fps = 0
    private var tps = 20.0
    private var ping = 0

    override val hasHUD: Boolean get() = true
    private val _hud by lazy {
        HUDSetting(
            name = "FPS/TPS/Ping",
            description = "Shows FPS, TPS, and ping on screen.",
            draw = ::drawHUD,
            element = HUDElement(x = 10, y = 10, scale = 1.0f)
        )
    }
    override val hud: HUDSetting? get() = _hud

    init {
        HUDRenderer.register(_hud)

        ClientTickEvents.END_CLIENT_TICK.register { mc ->
            val debug = mc.debug
            fps = debug.fps
            tps = 20.0
            ping = mc.networkHandler?.let { it.player?.ping ?: 0 } ?: 0
        }
    }

    private fun drawHUD(g: GuiGraphics, example: Boolean): Pair<Int, Int> {
        val font = Minecraft.getInstance().textRenderer
        val lineHeight = font.lineHeight
        var y = 0
        var maxW = 0

        val lines = listOf(
            "§fFPS: §a$fps",
            "§fTPS: §a${tps.toInt()}",
            "§fPing: §a$ping ms"
        )

        for (line in lines) {
            val w = drawText(g, font, line, 0, y, -1)
            if (w > maxW) maxW = w
            y += lineHeight
        }

        return Pair(maxW, y)
    }

    override fun onEnable() {
        _hud.enabled = true
    }

    override fun onDisable() {
        _hud.enabled = false
    }
}
