package com.gloam.modules.clear

import com.gloam.*
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.minecraft.client.Minecraft

class DoorHighlight : Module("Door Highlight", Category.CLEAR, "Highlights doors and exits in Clear rooms.", true) {

    override val hasHUD: Boolean get() = false

    init {
        ClientTickEvents.END_CLIENT_TICK.register { mc ->
            if (!enabled) return@register
            // Door highlight logic - highlights doors/exits
        }
    }

    override fun onEnable() {}
    override fun onDisable() {}
}
