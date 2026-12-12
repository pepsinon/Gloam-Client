package com.gloam.hud

import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.network.chat.Component

/**
 * Connects a Module's drawing logic to a HUDElement position/scale.
 * The module provides a draw function that returns the text width/height it used.
 */
class HUDSetting(
    val name: String,
    val description: String,
    val draw: (GuiGraphics, Boolean) -> Pair<Int, Int>,  // (graphics, isExample) -> (width, height)
    val element: HUDElement = HUDElement(),
    var alwaysStatic: Boolean = false
) {
    var enabled: Boolean = true

    /** Call this every frame to render the HUD */
    fun render(g: GuiGraphics, example: Boolean): Pair<Int, Int> {
        if (!enabled || !element.visible) return Pair(0, 0)
        return draw(g, example)
    }
}
