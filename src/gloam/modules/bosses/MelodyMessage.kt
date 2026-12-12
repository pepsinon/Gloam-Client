package com.gloam.modules.bosses

import com.gloam.*
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.minecraft.client.Minecraft
import net.minecraft.network.chat.Component

class MelodyMessage : Module("Melody Message", Category.BOSSES, "Shows melody cues during boss fights.", true) {

    override val hasHUD: Boolean get() = false

    init {
        ClientTickEvents.END_CLIENT_TICK.register { mc ->
            if (!enabled) return@register
            // Melody message logic - shows melody cues in chat
        }
    }

    override fun onEnable() {}
    override fun onDisable() {}
}
