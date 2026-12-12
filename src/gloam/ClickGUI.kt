package com.gloam

import com.gloam.hud.HUDRenderer
import com.gloam.hud.HUDSetting
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.screen.Screen
import net.minecraft.client.gui.widget.ButtonWidget
import net.minecraft.text.Text

class ClickGUI : Screen(Text.literal("Gloam Client")) {

    private val mc: Minecraft = Minecraft.getInstance()
    private var categoryButtons = mutableListOf<ButtonWidget>()
    private var moduleButtons = mutableListOf<ButtonWidget>()
    private var selectedCategory: Category? = null
    private var buttonWidth = 0
    private var buttonHeight = 20
    private var buttonPadding = 5
    private var startY = 30

    override fun init() {
        super.init()
        buttonWidth = (mc.window.width / 3).toInt() - 20
        createCategoryButtons()
        createModuleButtons()
    }

    private fun createCategoryButtons() {
        categoryButtons.clear()
        val categories = Category.values() + Category.HUD_EDIT
        val x = 10
        var y = startY
        for (cat in categories) {
            val btn = ButtonWidget.builder(
                Text.literal(cat.displayName)
            ) { _ ->
                selectedCategory = cat
                createModuleButtons()
            }
            .dimensions(x, y, buttonWidth, buttonHeight)
            .build()
            categoryButtons.add(btn)
            addDrawableChild(btn)
            y += buttonHeight + buttonPadding
        }
    }

    private fun createModuleButtons() {
        moduleButtons.clear()
        val modules = if (selectedCategory == Category.HUD_EDIT) {
            // Show only modules that have HUD settings
            ModuleManager.getAllModules().filter { it.hasHUD }
        } else if (selectedCategory != null) {
            ModuleManager.getModulesByCategory(selectedCategory!!)
        } else {
            ModuleManager.getAllModules()
        }

        val x = 10 + buttonWidth + 20
        var y = startY
        for (module in modules) {
            val state = if (module.enabled) "§aON" else "§cOFF"
            val btn = ButtonWidget.builder(
                Text.literal("${module.name} $state")
            ) { _ ->
                module.toggle()
                createModuleButtons()
            }
            .dimensions(x, y, buttonWidth, buttonHeight)
            .build()
            moduleButtons.add(btn)
            addDrawableChild(btn)
            y += buttonHeight + buttonPadding
        }

        // Add "Edit HUDs" button when viewing HUD category
        if (selectedCategory == Category.HUD_EDIT) {
            val editBtn = ButtonWidget.builder(
                Text.literal("§6Open HUD Editor")
            ) { _ ->
                HUDEditorScreen.open()
            }
            .dimensions(x, y, buttonWidth, buttonHeight)
            .build()
            moduleButtons.add(editBtn)
            addDrawableChild(editBtn)
        }
    }

    override fun render(tickDelta: Float, mouseX: Double, mouseY: Double) {
        renderBackground(tickDelta)
        drawCenteredText(mc.textRenderer, title, mc.window.width / 2, 15, 0xFFFFFF)

        if (selectedCategory != null) {
            drawText(mc.textRenderer, "Category: ${selectedCategory!!.displayName}", 10 + buttonWidth + 20, 10, 0xFFFFFFFF)
        } else {
            drawText(mc.textRenderer, "All Modules", 10 + buttonWidth + 20, 10, 0xFFFFFFFF)
        }

        drawText(mc.textRenderer, "Right Shift to close", 10, mc.window.height - 25, 0x808080)
        drawText(mc.textRenderer, "Gloam v${GloamClient.VERSION}", mc.window.width - 100, mc.window.height - 25, 0x808080)

        super.render(tickDelta, mouseX, mouseY)
    }

    override fun keyPressed(keyCode: Int, scanCode: Int, modifiers: Int): Boolean {
        if (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_RIGHT_SHIFT) {
            close()
            return true
        }
        return super.keyPressed(keyCode, scanCode, modifiers)
    }

    companion object {
        var isOpen = false
            private set

        fun open() {
            val mc = Minecraft.getInstance()
            mc.setScreen(ClickGUI())
            isOpen = true
        }

        fun close() {
            val mc = Minecraft.getInstance()
            mc.setScreen(null)
            isOpen = false
            HUDRenderer.setEditorOpen(false)
        }
    }
}
