package com.gloam.modules.inventory

import com.gloam.*
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.minecraft.client.Minecraft

class TooltipScroll : Module("Tooltip Scroll", Category.INVENTORY, "Scrollable and scalable item tooltips.", true) {

    override val hasHUD: Boolean get() = false

    init {
        ClientTickEvents.END_CLIENT_TICK.register { mc ->
            if (!enabled) return@register
            // Tooltip scroll logic - allows scrolling long tooltips
        }
    }

    override fun onEnable() {}
    override fun onDisable() {}
}
