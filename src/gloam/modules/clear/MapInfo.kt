package com.gloam.modules.clear

import com.gloam.*
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.minecraft.client.Minecraft

class MapInfo : Module("Map Info", Category.CLEAR, "Displays information about the current Clear map layout.", true) {

    override val hasHUD: Boolean get() = false

    init {
        ClientTickEvents.END_CLIENT_TICK.register { mc ->
            if (!enabled) return@register
            // Map info logic - shows room type, floor, etc.
        }
    }

    override fun onEnable() {}
    override fun onDisable() {}
}
