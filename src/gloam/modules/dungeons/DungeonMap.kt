package com.gloam.modules.dungeons

import com.gloam.*
import com.gloam.hud.*
import com.gloam.hud.Draw.*
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics

class DungeonMap : Module("Dungeon Map", Category.DUNGEONS, "Shows an overhead map of the current dungeon room.", true) {

    // Map state - updated each tick
    private var roomName = "Unknown"
    private var roomWidth = 60
    private var roomHeight = 40
    private var playerX = 30
    private var playerY = 20

    // HUD backing
    override val hasHUD: Boolean get() = true
    private val _hud by lazy {
        HUDSetting(
            name = "Dungeon Map",
            description = "Overhead map of the current dungeon room.",
            draw = ::drawHUD,
            element = HUDElement(x = 10, y = 50, scale = 1.0f)
        )
    }
    override val hud: HUDSetting? get() = _hud

    init {
        // Register HUD with the renderer
        HUDRenderer.register(_hud)

        // Update map data each tick
        ClientTickEvents.END_CLIENT_TICK.register { mc ->
            if (mc.player != null && mc.level != null) {
                roomName = "Dungeon Room"
                playerX = (mc.player.x / 16).toInt().absolute % roomWidth
                playerY = (mc.player.z / 16).toInt().absolute % roomHeight
            }
        }
    }

    private fun drawHUD(g: GuiGraphics, example: Boolean): Pair<Int, Int> {
        val font = Minecraft.getInstance().textRenderer

        if (example) {
            drawFill(g, 0, 0, roomWidth + 4, roomHeight + 4, 0x40000000)
            drawOutline(g, 0, 0, roomWidth + 4, roomHeight + 4, 0xFFFFFFFF, 1f)
            drawText(g, font, roomName, 2, 2, 0xFFFFFF)
            drawFill(g, playerX + 2, playerY + 2, playerX + 4, playerY + 4, 0xFF00FF00)
            return Pair(roomWidth + 4, roomHeight + 4)
        }

        if (!_hud.element.visible) return Pair(0, 0)

        drawFill(g, 0, 0, roomWidth + 4, roomHeight + 4, 0x20000000)
        drawOutline(g, 0, 0, roomWidth + 4, roomHeight + 4, 0xFFFFFFFF, 1f)
        drawText(g, font, roomName, 2, 2, 0xFFFFFF)
        drawFill(g, playerX + 2, playerY + 2, playerX + 4, playerY + 4, 0xFF00FF00)

        return Pair(roomWidth + 4, roomHeight + 4)
    }

    override fun onEnable() {
        _hud.enabled = true
    }

    override fun onDisable() {
        _hud.enabled = false
    }
}
