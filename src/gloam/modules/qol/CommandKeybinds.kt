package com.gloam.modules.qol

import com.gloam.*
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.minecraft.client.Minecraft
import net.minecraft.client.option.KeyBinding
import org.lwjgl.glfw.GLFW

class CommandKeybinds : Module("Command Keybinds", Category.QOL, "Bind commands to keys for quick execution.", true) {

    override val hasHUD: Boolean get() = false

    private val keybinds = mutableMapOf<String, KeyBinding>()

    init {
        // Register default keybinds
        registerKeybind("stats", GLFW.GLFW_KEY_F3)
        registerKeybind("tps", GLFW.GLFW_KEY_F4)

        ClientTickEvents.END_CLIENT_TICK.register { mc ->
            if (!enabled) return@register
            val player = mc.player ?: return@register
            for ((cmd, key) in keybinds) {
                if (key.wasPressed()) {
                    player.sendCommand(cmd)
                }
            }
        }
    }

    private fun registerKeybind(command: String, key: Int) {
        val kb = KeyBinding(
            "key.gloam.cmd.$command",
            net.minecraft.client.util.InputUtil.Type.KEYSYM,
            key,
            "category.gloam"
        )
        keybinds[command] = kb
        net.fabricmc.fabric.api.client.keybinding.KeyBindingRegistryHelper.registerKeyBinding(kb)
    }

    override fun onEnable() {}
    override fun onDisable() {}
}
