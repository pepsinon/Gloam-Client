package com.gloam.modules.qol

import com.gloam.*
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.minecraft.client.Minecraft

class GyroOutline : Module("Gyro Outline", Category.QOL, "Range outline for gyro mechanics.", true) {

    override val hasHUD: Boolean get() = false

    init {
        ClientTickEvents.END_CLIENT_TICK.register { mc ->
            if (!enabled) return@register
            // Gyro range outline logic would go here
        }
    }

    override fun onEnable() {}
    override fun onDisable() {}
}
