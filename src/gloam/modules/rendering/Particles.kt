package com.gloam.modules.rendering

import com.gloam.*
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.minecraft.client.Minecraft

class Particles : Module("Particles", Category.RENDERING, "Particle effects and hiders.", true) {

    override val hasHUD: Boolean get() = false

    init {
        ClientTickEvents.END_CLIENT_TICK.register { mc ->
            if (!enabled) return@register
            // Particle logic - hide or modify particles
        }
    }

    override fun onEnable() {}
    override fun onDisable() {}
}
