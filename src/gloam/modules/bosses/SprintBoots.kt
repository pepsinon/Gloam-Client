package com.gloam.modules.bosses

import com.gloam.*
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.minecraft.client.Minecraft

class SprintBoots : Module("Sprint Boots", Category.BOSSES, "Sprint boot mechanics tracking.", true) {

    override val hasHUD: Boolean get() = false

    init {
        ClientTickEvents.END_CLIENT_TICK.register { mc ->
            if (!enabled) return@register
            // Sprint boots tracking logic
        }
    }

    override fun onEnable() {}
    override fun onDisable() {}
}
