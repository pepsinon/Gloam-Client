package com.gloam.modules.clear

import com.gloam.*
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.minecraft.client.Minecraft

class BloodCamp : Module("Blood Camp", Category.CLEAR, "Tracker for Blood Camp events in Clear.", true) {

    override val hasHUD: Boolean get() = false

    init {
        ClientTickEvents.END_CLIENT_TICK.register { mc ->
            if (!enabled) return@register
            // Blood Camp tracker logic
        }
    }

    override fun onEnable() {}
    override fun onDisable() {}
}
