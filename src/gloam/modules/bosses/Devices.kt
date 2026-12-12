package com.gloam.modules.bosses

import com.gloam.*
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.minecraft.client.Minecraft

class Devices : Module("Devices", Category.BOSSES, "Device management for boss mechanics.", true) {

    override val hasHUD: Boolean get() = false

    init {
        ClientTickEvents.END_CLIENT_TICK.register { mc ->
            if (!enabled) return@register
            // Device management logic
        }
    }

    override fun onEnable() {}
    override fun onDisable() {}
}
