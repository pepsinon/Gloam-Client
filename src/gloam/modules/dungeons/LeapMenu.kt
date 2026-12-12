package com.gloam.modules.dungeons

import com.gloam.*
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.minecraft.client.Minecraft

class LeapMenu : Module("Leap Menu", Category.DUNGEONS, "Interactive leap menu for navigating dungeon floors.", true) {

    override val hasHUD: Boolean get() = false

    private var leapMenuOpen = false

    init {
        ClientTickEvents.END_CLIENT_TICK.register { mc ->
            if (!enabled) return@register
            // Leap menu logic - shows floor options when holding leap item
        }
    }

    override fun onEnable() {}
    override fun onDisable() {}
}
