package com.adm.features.impl.skyblock

import com.adm.clickgui.settings.impl.ActionSetting
import com.adm.features.Module
import com.adm.utils.sendCommand
import com.mojang.blaze3d.platform.InputConstants

/** Opens the bundled SkyBlockPv profile viewer (the modern one /pv uses). */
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
        // SkyBlockPv owns /pv; /gloampv still opens the old viewer.
        sendCommand("pv")
    }
}
