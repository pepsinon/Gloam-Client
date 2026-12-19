package com.adm.features.impl.skyblock

import com.adm.clickgui.settings.impl.ActionSetting
import com.adm.features.Module
import com.engineerclient.skyblock.pv.PvScreen
import com.mojang.blaze3d.platform.InputConstants

/** Opens Gloam's Hypixel SkyBlock profile viewer. */
object ProfileViewer : Module(
    name = "Profile Viewer",
    description = "Opens the SkyBlock profile viewer for yourself.",
    key = InputConstants.KEY_P
) {
    private val open by ActionSetting("Open Viewer", desc = "Opens the profile viewer for yourself.") { openSelf() }

    override fun onKeybind() {
        openSelf()
    }

    private fun openSelf() {
        mc.schedule { mc.gui.setScreen(PvScreen(mc.user.name)) }
    }
}
