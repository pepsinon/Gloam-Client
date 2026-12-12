package com.gloam.modules.rendering

import com.gloam.*
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.minecraft.client.Minecraft

class Camera : Module("Camera", Category.RENDERING, "Camera controls and tweaks.", true) {

    override val hasHUD: Boolean get() = false

    init {
        ClientTickEvents.END_CLIENT_TICK.register { mc ->
            if (!enabled) return@register
            // Camera logic - FOV, smoothing, shake reduction
        }
    }

    override fun onEnable() {}
    override fun onDisable() {}
}
