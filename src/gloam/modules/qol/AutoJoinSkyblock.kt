package com.gloam.modules.qol

import com.gloam.*
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.screen.TitleScreen
import net.minecraft.text.Text

class AutoJoinSkyblock : Module("Auto Join Skyblock", Category.QOL, "Replaces Realms button with Join Hypixel on title screen.", true) {

    override val hasHUD: Boolean get() = false

    init {
        ClientTickEvents.END_CLIENT_TICK.register { mc ->
            if (!enabled) return@register
            val screen = mc.currentScreen
            if (screen is TitleScreen) {
                // Replace Realms button with Join Hypixel
                val buttons = screen.buttons
                val realmsBtn = buttons.find { it.getMessage().getString().contains("Realms") }
                if (realmsBtn != null) {
                    // In a real implementation we'd modify the button text/action
                    // For now, just log that we found it
                }
            }
        }
    }

    override fun onEnable() {}
    override fun onDisable() {}
}
