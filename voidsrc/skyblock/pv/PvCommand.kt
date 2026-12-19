package com.engineerclient.skyblock.pv

import com.adm.AdmMod.mc
import com.github.stivais.commodore.Commodore
import com.github.stivais.commodore.utils.GreedyString

object PvCommand {
    val commands: List<Commodore> = listOf(
        Commodore("pv") { runs { name: GreedyString? -> open(name) } },
        Commodore("gloampv") { runs { name: GreedyString? -> open(name) } },
        Commodore("voidpv") { runs { name: GreedyString? -> open(name) } },
    )

    private fun open(arg: GreedyString?) {
        val name = arg?.string?.trim()?.takeIf { it.isNotEmpty() } ?: mc.user.name
        mc.schedule { mc.setScreenAndShow(PvScreen(name)) }
    }
}
