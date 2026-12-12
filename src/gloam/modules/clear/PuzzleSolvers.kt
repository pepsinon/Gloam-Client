package com.gloam.modules.clear

import com.gloam.*
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.minecraft.client.Minecraft

class PuzzleSolvers : Module("Puzzle Solvers", Category.CLEAR, "Solvers for Clear puzzle rooms.", true) {

    override val hasHUD: Boolean get() = false

    init {
        ClientTickEvents.END_CLIENT_TICK.register { mc ->
            if (!enabled) return@register
            // Puzzle solver logic - helps solve Water Board, etc.
        }
    }

    override fun onEnable() {}
    override fun onDisable() {}
}
