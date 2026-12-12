package com.gloam.modules.clear

import com.gloam.*
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.minecraft.client.Minecraft

class SecretWaypoints : Module("Secret Waypoints", Category.CLEAR, "Shows secret room waypoints in Clear.", true) {

    override val hasHUD: Boolean get() = false

    init {
        ClientTickEvents.END_CLIENT_TICK.register { mc ->
            if (!enabled) return@register
            // Secret waypoints logic - marks secret room locations
        }
    }

    override fun onEnable() {}
    override fun onDisable() {}
}
