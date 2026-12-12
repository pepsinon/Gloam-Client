package com.gloam.modules.dungeons

import com.gloam.*
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.minecraft.client.Minecraft

class Highlights : Module("Highlights", Category.DUNGEONS, "Highlights mobs, chests, and important entities in dungeons.", true) {

    override val hasHUD: Boolean get() = false

    init {
        ClientTickEvents.END_CLIENT_TICK.register { mc ->
            if (!enabled) return@register
            // Entity highlight logic - draws boxes around important mobs/chests
        }
    }

    override fun onEnable() {}
    override fun onDisable() {}
}
