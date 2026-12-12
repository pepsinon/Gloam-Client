package com.gloam.modules.rendering

import com.gloam.*
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.minecraft.client.Minecraft

class BlockOverlay : Module("Block Overlay", Category.RENDERING, "Overlay blocks in the world.", true) {

    override val hasHUD: Boolean get() = false

    init {
        ClientTickEvents.END_CLIENT_TICK.register { mc ->
            if (!enabled) return@register
            // Block overlay logic - highlights specific blocks
        }
    }

    override fun onEnable() {}
    override fun onDisable() {}
}
