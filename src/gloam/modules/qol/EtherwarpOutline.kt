package com.gloam.modules.qol

import com.gloam.*
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.minecraft.client.Minecraft

class EtherwarpOutline : Module("Etherwarp Outline", Category.QOL, "Custom outline color and sound for etherwarp.", true) {

    override val hasHUD: Boolean get() = false

    init {
        ClientTickEvents.END_CLIENT_TICK.register { mc ->
            if (!enabled) return@register
            // Etherwarp outline logic would go here
            // Detects when player is holding an etherwarp item and draws outline
        }
    }

    override fun onEnable() {}
    override fun onDisable() {}
}
