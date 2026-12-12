package com.gloam.modules.bosses

import com.gloam.*
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.minecraft.client.Minecraft

class BossTimers : Module("Timers", Category.BOSSES, "Boss fight timers and countdowns.", true) {

    override val hasHUD: Boolean get() = false

    private val timers = mutableMapOf<String, Int>()

    init {
        ClientTickEvents.END_CLIENT_TICK.register { mc ->
            if (!enabled) return@register
            // Boss timer logic - countdowns for boss mechanics
            for ((name, time) in timers.toMutableMap()) {
                if (time > 0) {
                    timers[name] = time - 1
                }
            }
        }
    }

    fun addTimer(name: String, seconds: Int) {
        timers[name] = seconds
    }

    override fun onEnable() {}
    override fun onDisable() {}
}
