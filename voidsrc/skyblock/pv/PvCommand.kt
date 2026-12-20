package com.engineerclient.skyblock.pv

import com.adm.AdmMod.mc
import com.github.stivais.commodore.Commodore
import com.github.stivais.commodore.utils.GreedyString
import net.fabricmc.loader.api.FabricLoader

object PvCommand {
    val commands: List<Commodore> = buildList {
        // SkyBlockPv is bundled and owns /pv; only register ours if it isn't loaded.
        if (!FabricLoader.getInstance().isModLoaded("skyblockpv")) {
            add(Commodore("pv") { runs { name: GreedyString? -> open(name) } })
        }
        add(Commodore("gloampv") { runs { name: GreedyString? -> open(name) } })
        // Unified storage overlay (/storage opens Gloam's viewer, not Hypixel's menu).
        add(Commodore("storage") { runs { _: GreedyString? ->
            mc.schedule { mc.setScreenAndShow(com.engineerclient.skyblock.StorageScreen(mc.gui.screen())) }
        } })
    }

    private fun open(arg: GreedyString?) {
        val name = arg?.string?.trim()?.takeIf { it.isNotEmpty() } ?: mc.user.name
        mc.schedule { mc.setScreenAndShow(PvScreen(name)) }
    }
}
