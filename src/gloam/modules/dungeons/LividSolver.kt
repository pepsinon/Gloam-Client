package com.gloam.modules.dungeons

import com.gloam.*
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.minecraft.client.Minecraft

class LividSolver : Module("Livid Solver", Category.DUNGEONS, "Solver for the Livid boss fight mechanics.", true) {

    override val hasHUD: Boolean get() = false

    init {
        ClientTickEvents.END_CLIENT_TICK.register { mc ->
            if (!enabled) return@register
            // Livid solver logic - tracks phases and suggests safe spots
        }
    }

    override fun onEnable() {}
    override fun onDisable() {}
}
