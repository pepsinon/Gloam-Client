package com.gloam.hud

import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.network.chat.Component

/** Draw text at position, return the width drawn */
fun GuiGraphics.drawText(font: Font, text: String, x: Int, y: Int, color: Int = 0xFFFFFF, shadow: Boolean = true): Int {
    val component = Component.literal(text)
    this.drawString(font, component, x, y, color, shadow)
    return font.width(text)
}

/** Draw centered text within a width, return width */
fun GuiGraphics.drawCenteredText(font: Font, text: String, x0: Int, y0: Int, x1: Int, y1: Int, color: Int = 0xFFFFFF): Int {
    val w = font.width(text)
    val h = font.lineHeight
    val tx = x0 + (x1 - x0 - w) / 2
    val ty = y0 + (y1 - y0 - h) / 2
    this.drawString(font, Component.literal(text), tx, ty, color)
    return w
}

/** Draw a filled rectangle */
fun GuiGraphics.drawFill(x0: Int, y0: Int, x1: Int, y1: Int, color: Int) {
    this.fill(x0, y0, x1, y1, color)
}

/** Draw an outlined rectangle */
fun GuiGraphics.drawOutline(x0: Int, y0: Int, x1: Int, y1: Int, color: Int, width: Float = 1.0f) {
    val w = width.coerceAtLeast(1).toInt()
    this.fill(x0, y0, x1, y0 + w, color) // top
    this.fill(x0, y1 - w, x1, y1, color) // bottom
    this.fill(x0, y0, x0 + w, y1, color) // left
    this.fill(x1 - w, y0, x1, y1, color) // right
}
