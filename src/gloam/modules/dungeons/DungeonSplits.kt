package com.gloam.modules.dungeons

import com.gloam.*
import com.gloam.hud.*
import com.gloam.hud.Draw.*
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics

class DungeonSplits : Module("Splits", Category.DUNGEONS, "Tracks split times for dungeon runs.", true) {

    override val hasHUD: Boolean get() = true
    private val _hud by lazy {
        HUDSetting(
            name = "Splits",
            description = "Split times for dungeon runs.",
            draw = ::drawHUD,
            element = HUDElement(x = 10, y = 80, scale = 1.0f)
        )
    }
    override val hud: HUDSetting? get() = _hud

    private val splits = mutableListOf<String>()
    private var currentSplit = 0

    init {
        HUDRenderer.register(_hud)

        ClientTickEvents.END_CLIENT_TICK.register { mc ->
            if (!enabled) return@register
            // Split tracking logic - would detect phase changes and record times
        }
    }

    private fun drawHUD(g: GuiGraphics, example: Boolean): Pair<Int, Int> {
        val font = Minecraft.getInstance().textRenderer
        val lineHeight = font.lineHeight
        var y = 0
        var maxW = 0

        if (example) {
            drawText(g, font, "§fSplit 1: §a12.34s", 0, 0, -1)
            drawText(g, font, "§fSplit 2: §a23.45s", 0, lineHeight, -1)
            return Pair(font.width("§fSplit 2: §a23.45s"), lineHeight * 2)
        }

        if (!_hud.element.visible) return Pair(0, 0)

        for (split in splits) {
            val w = drawText(g, font, split, 0, y, -1)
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
