package com.gloam.hud

import com.gloam.ClickGUI
import com.gloam.Module
import com.gloam.ModuleManager
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.screen.Screen
import net.minecraft.client.gui.widget.ButtonWidget
import net.minecraft.client.gui.widget.TextFieldWidget
import net.minecraft.text.Text

/**
 * Dedicated screen for editing all HUD widgets.
 * Lists every module that has a HUD, with toggle, position, and scale controls.
 */
class HUDEditorScreen : Screen(Text.literal("Gloam - Edit HUDs")) {

    private val mc: Minecraft = Minecraft.getInstance()
    private var entryButtons = mutableListOf<ButtonWidget>()
    private var scrollY = 0
    private var entryHeight = 45
    private var entryPadding = 8
    private var startY = 30

    // Currently selected HUD for detailed editing
    private var selectedHUD: HUDSetting? = null
    private var xField: TextFieldWidget? = null
    private var yField: TextFieldWidget? = null
    private var scaleField: TextFieldWidget? = null

    override fun init() {
        super.init()
        buildList()
        buildDetailPanel()
    }

    private fun buildList() {
        entryButtons.clear()
        val hudModules = ModuleManager.getAllModules().filter { it.hasHUD && it.hud != null }

        val x = 10
        var y = startY
        val listW = 220

        for (module in hudModules) {
            val hud = module.hud!!
            val state = if (hud.enabled) "§aON" else "§cOFF"
            val btn = ButtonWidget.builder(
                Text.literal("${module.name} $state")
            ) { _ ->
                selectedHUD = hud
                buildDetailPanel()
            }
            .dimensions(x, y, listW, 20)
            .build()
            entryButtons.add(btn)
            addDrawableChild(btn)
            y += entryHeight
        }
    }

    private fun buildDetailPanel() {
        // Remove old detail fields
        xField?.let { removeDrawableChild(it) }
        yField?.let { removeDrawableChild(it) }
        scaleField?.let { removeDrawableChild(it) }

        val detailX = 250
        val detailY = startY
        val fieldW = 100

        if (selectedHUD != null) {
            val hud = selectedHUD!!
            val el = hud.element

            // Name label
            val nameBtn = ButtonWidget.builder(
                Text.literal("§f${hud.name}")
            ) { _ ->
                hud.enabled = !hud.enabled
                buildList()
            }
            .dimensions(detailX, detailY, 200, 20)
            .build()
            addDrawableChild(nameBtn)

            // X field
            xField = TextFieldWidget(mc.textRenderer, detailX, detailY + 28, fieldW, 20, Text.literal("X"))
            xField?.setText(el.x.toString())
            xField?.setChangedListener { str ->
                try { el.x = str.toInt() } catch (_: NumberFormatException) {}
            }
            addDrawableChild(xField!!)

            // Y field
            yField = TextFieldWidget(mc.textRenderer, detailX + fieldW + 10, detailY + 28, fieldW, 20, Text.literal("Y"))
            yField?.setText(el.y.toString())
            yField?.setChangedListener { str ->
                try { el.y = str.toInt() } catch (_: NumberFormatException) {}
            }
            addDrawableChild(yField!!)

            // Scale field
            scaleField = TextFieldWidget(mc.textRenderer, detailX + fieldW * 2 + 20, detailY + 28, fieldW, 20, Text.literal("Scale"))
            scaleField?.setText(el.scale.toString())
            scaleField?.setChangedListener { str ->
                try { el.scale = str.toFloat() } catch (_: NumberFormatException) {}
            }
            addDrawableChild(scaleField!!)

            // Reset position button
            val resetBtn = ButtonWidget.builder(
                Text.literal("§cReset Pos")
            ) { _ ->
                el.x = 10
                el.y = 10
                xField?.setText("10")
                yField?.setText("10")
            }
            .dimensions(detailX, detailY + 55, 100, 20)
            .build()
            addDrawableChild(resetBtn)

            // Visibility toggle info
            val visText = if (el.visible) "§aVisible" else "§cHidden"
            val visBtn = ButtonWidget.builder(
                Text.literal("Visibility: $visText")
            ) { _ ->
                el.visible = !el.visible
                buildDetailPanel()
            }
            .dimensions(detailX + 110, detailY + 55, 100, 20)
            .build()
            addDrawableChild(visBtn)
        }

        // Done button
        val doneBtn = ButtonWidget.builder(
            Text.literal("§cDone")
        ) { _ ->
            ClickGUI.open()
        }
        .dimensions(detailX, mc.window.height - 40, 100, 25)
        .build()
        addDrawableChild(doneBtn)
    }

    override fun render(tickDelta: Float, mouseX: Double, mouseY: Double) {
        renderBackground(tickDelta)
        drawCenteredText(mc.textRenderer, title, mc.window.width / 2, 15, 0xFFFFFF)
        drawText(mc.textRenderer, "HUD Editor", 10, 10, 0xFFFFFFFF)
        drawText(mc.textRenderer, "Click a module to edit its position/scale", 10, 30, 0x808080)

        if (selectedHUD != null) {
            val hud = selectedHUD!!
            val el = hud.element
            drawText(mc.textRenderer, "§7Editing: ${hud.name}", 250, startY - 10, 0xFFFFFFFF)
            drawText(mc.textRenderer, "§eX:", 250, startY + 25, 0xFFFFFFFF)
            drawText(mc.textRenderer, "§eY:", 250 + 110, startY + 25, 0xFFFFFFFF)
            drawText(mc.textRenderer, "§eScale:", 250 + 220, startY + 25, 0xFFFFFFFF)
        }

        super.render(tickDelta, mouseX, mouseY)
    }

    companion object {
        var isOpen = false
            private set

        fun open() {
            val mc = Minecraft.getInstance()
            mc.setScreen(HUDEditorScreen())
            isOpen = true
        }

        fun close() {
            val mc = Minecraft.getInstance()
            mc.setScreen(null)
            isOpen = false
        }
    }
}
