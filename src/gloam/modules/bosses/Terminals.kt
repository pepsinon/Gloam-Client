package com.gloam.modules.bosses

import com.gloam.*
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.minecraft.client.Minecraft

class Terminals : Module("Terminals", Category.BOSSES, "Terminal solving and tracking for boss fights.", true) {

    override val hasHUD: Boolean get() = false

    init {
        ClientTickEvents.END_CLIENT_TICK.register { mc ->
            if (!enabled) return@register
            // Terminal solver logic - shows which terminal to activate
        }
    }

    override fun onEnable() {}
    override fun onDisable() {}
}
