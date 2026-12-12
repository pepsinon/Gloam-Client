package com.gloam.modules.clear

import com.gloam.*
import com.gloam.hud.*
import com.gloam.hud.Draw.*
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics

class ClearMap : Module("Dungeon Map", Category.CLEAR, "Overhead map for Clear (catacombs) floors.", true) {

    override val hasHUD: Boolean get() = true
    private val _hud by lazy {
        HUDSetting(
            name = "Clear Map",
            description = "Overhead map of the current Clear room.",
            draw = ::drawHUD,
            element = HUDElement(x = 10, y = 120, scale = 1.0f)
        )
    }
    override val hud: HUDSetting? get() = _hud

    private var roomName = "Clear Room"
    private var mapW = 80
    private var mapH = 60

    init {
        HUDRenderer.register(_hud)

        ClientTickEvents.END_CLIENT_TICK.register { mc ->
            if (!enabled) return@register
            val player = mc.player ?: return@register
            roomName = "Clear - ${mc.level.dimension.location.toString()}"
        }
    }

    private fun drawHUD(g: GuiGraphics, example: Boolean): Pair<Int, Int> {
        val font = Minecraft.getInstance().textRenderer

        if (example) {
            drawFill(g, 0, 0, mapW, mapH, 0x40000000)
            drawOutline(g, 0, 0, mapW, mapH, 0xFFFFFFFF, 1f)
            drawText(g, font, roomName, 2, 2, 0xFFFFFF)
            return Pair(mapW, mapH)
        }

        if (!_hud.element.visible) return Pair(0, 0)

        drawFill(g, 0, 0, mapW, mapH, 0x20000000)
        drawOutline(g, 0, 0, mapW, mapH, 0xFFFFFFFF, 1f)
        drawText(g, font, roomName, 2, 2, 0xFFFFFF)

        return Pair(mapW, mapH)
    }

    override fun onEnable() {
        _hud.enabled = true
    }

    override fun onDisable() {
        _hud.enabled = false
    }
}
