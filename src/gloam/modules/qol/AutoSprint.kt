package com.gloam.modules.qol

import com.gloam.*
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.minecraft.client.Minecraft

class AutoSprint : Module("Auto Sprint", Category.QOL, "Automatically sprints when moving forward.", true) {

    override val hasHUD: Boolean get() = false

    init {
        ClientTickEvents.END_CLIENT_TICK.register { mc ->
            if (!enabled) return@register
            val player = mc.player ?: return@register
            // Only sprint if moving forward and not sneaking
            if (player.input.movingForward > 0 && !player.input.shiftKeyDown) {
                player.sprinting = true
            }
        }
    }

    override fun onEnable() {}
    override fun onDisable() {}
}
