package com.gloam.modules.dungeons

import com.gloam.*
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.minecraft.client.Minecraft

class TerracottaTimer : Module("Terracotta Timer", Category.DUNGEONS, "Timer for terracotta mechanics in dungeons.", true) {

    override val hasHUD: Boolean get() = false

    private var timerSeconds = 0
    private var timerActive = false

    init {
        ClientTickEvents.END_CLIENT_TICK.register { mc ->
            if (!enabled) return@register
            // Terracotta timer logic - counts down terracotta mechanics
            if (timerActive && timerSeconds > 0) {
                timerSeconds--
            }
        }
    }

    fun startTimer(seconds: Int) {
        timerSeconds = seconds
        timerActive = true
    }

    override fun onEnable() {}
    override fun onDisable() {}
}
