package com.gloam.hud

import com.gloam.Logger
import com.gloam.GloamClient
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics

/**
 * Renders all active HUDs every frame via Fabric's HudRenderCallback.
 */
object HUDRenderer : HudRenderCallback {

    /** All registered HUD settings, in render order */
    private val hudSettings = mutableListOf<HUDSetting>()

    /** Whether the HUD editor is open (editor draws its own examples) */
    var editorOpen: Boolean = false
        private set

    fun register(hud: HUDSetting) {
        hudSettings.add(hud)
        Logger.debug("Registered HUD: ${hud.name}")
    }

    fun unregister(hud: HUDSetting) {
        hudSettings.remove(hud)
    }

    /** Call this to enable/disable editor mode */
    fun setEditorOpen(open: Boolean) {
        editorOpen = open
    }

    override fun onHudRender(context: GuiGraphics, tickDelta: Float) {
        if (editorOpen) return // Editor draws its own examples

        val mc = Minecraft.getInstance()
        val font = mc.textRenderer

        for (hud in hudSettings) {
            if (!hud.enabled || !hud.element.visible) continue

            val el = hud.element
            val left = el.x
            val top = el.y
            val factor = el.scale
            val boxW = el.width.coerceAtLeast(1)
            val boxH = el.height.coerceAtLeast(1)

            // Scale about center
            val boxX = left + ((factor - 1f) * boxW / 2f).roundToInt()
            val boxY = top + ((factor - 1f) * boxH / 2f).roundToInt()

            context.getMatrices().push()
            context.getMatrices().translate(boxX.toFloat(), boxY.toFloat(), 0f)
            if (factor != 1f) {
                val pivotX = boxX + boxW / 2f
                val pivotY = boxY + boxH / 2f
                context.getMatrices().translate(pivotX, pivotY)
                context.getMatrices().scale(factor, factor, 1f)
                context.getMatrices().translate(-pivotX, -pivotY)
            }

            try {
                val (w, h) = hud.render(context, false)
                el.width = w
                el.height = h
            } catch (e: Exception) {
                Logger.error("[Gloam HUD] Error rendering ${hud.name}", e)
            }

            context.getMatrices().pop()
        }
    }
}
