package com.engineerclient.misc

import com.adm.events.LevelEvent
import com.adm.events.core.on
import com.engineerclient.performance.AeternaModule

/** Frees the unbounded per-session caches on world change, keeping rendering caches. */
object CacheWorldCleaner {
    fun install() {
        on<LevelEvent.Load> {
            if (!AeternaModule.clearCachesOnWorldChange) return@on
            runCatching { com.engineerclient.render.PackDisabler.clearCache() }
            runCatching { com.engineerclient.misc.LeapOrder.clearCache() }
            runCatching { com.engineerclient.party.PartyChat.clearCache() }
            runCatching { com.engineerclient.skyblock.AdrDayRuns.clearCache() }
        }
    }
}
