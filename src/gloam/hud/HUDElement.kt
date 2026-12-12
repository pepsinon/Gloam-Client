package com.gloam.hud

/**
 * A single HUD widget's position, scale, and visibility state.
 * Each HUDSetting owns one of these.
 */
class HUDElement(
    var x: Int = 10,
    var y: Int = 10,
    var scale: Float = 1.0f,
    var visible: Boolean = true,
    val centerOffset: Boolean = false
) {
    /** Scaled width - set by the module after measuring its text */
    var width: Int = 0
    /** Scaled height - set by the module after measuring its text */
    var height: Int = 0

    fun scaledWidth() = (width * scale).toInt().coerceAtLeast(1)
    fun scaledHeight() = (height * scale).toInt().coerceAtLeast(1)
}
