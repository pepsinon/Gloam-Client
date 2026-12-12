package com.gloam.modules.rendering

import com.gloam.*
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.minecraft.client.Minecraft

class PackDisabler : Module("Pack Disabler", Category.RENDERING, "Disables resource packs that cause issues.", true) {

    override val hasHUD: Boolean get() = false

    init {
        ClientTickEvents.END_CLIENT_TICK.register { mc ->
            if (!enabled) return@register
            // Pack disabler logic - disables problematic resource packs
        }
    }

    override fun onEnable() {}
    override fun onDisable() {}
}
