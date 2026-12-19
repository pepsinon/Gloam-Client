package com.adm.features.impl.render

import com.mojang.blaze3d.platform.InputConstants
import com.adm.clickgui.ClickGUI
import com.adm.clickgui.GloamFonts
import com.adm.clickgui.HudManager
import com.adm.clickgui.settings.AlwaysActive
import com.adm.clickgui.settings.RenderableSetting.Companion.withDependency
import com.adm.clickgui.settings.impl.*
import com.adm.config.Profiles
import com.adm.features.ModuleManager
import com.adm.events.*
import com.adm.events.core.on
import com.adm.features.Category
import com.adm.features.Module
import com.adm.features.impl.dungeon.map.DungeonMap
import com.adm.utils.*
import com.adm.utils.skyblock.LocationUtils

@AlwaysActive
object ClickGUIModule : Module(
    name = "Click GUI",
    description = "Allows you to customize the UI.",
    key = InputConstants.KEY_RSHIFT
) {
    val hudSnap by NumberSetting("HUD Snap Distance", 5, 0..20, 1, desc = "How close a dragged HUD has to be to another to snap to it; 0 is off.", unit = "px")
    val timerPrefixes by BooleanSetting("Timer Prefixes", true, desc = "Labels like \"Rag:\" in front of timers; off hides them all, on leaves each timer's own toggle.")
    val clickGuiScale by NumberSetting("Click GUI Size", 2f, 1.0..4.0, 0.25, desc = "GUI scale the Click GUI is drawn at, whatever the video setting says.")
    val enableNotification by BooleanSetting("Chat notifications", true, desc = "Sends a message when you toggle a module with a keybind")
    val conflictWarnings by BooleanSetting("Show Conflict Warnings", true, desc = "Tells you once per session when an installed mod overlaps with a Gloam feature.")
    // Renamed from "Color" so saved blue values are ignored and the purple default applies.
    val clickGUIColor by ColorSetting("Theme Color", Color(150, 65, 190), desc = "The color of the Click GUI.")
    // Renamed so older saved font values are ignored; defaults to Minecraft's font.
    val menuFont by SelectorSetting("Interface Font", GloamFonts.MenuFont.MINECRAFT, desc = "Font in Gloam's menu: Minecraft's default, bundled Lato Bold, or regular Lato.")
    private val action by ActionSetting("Open HUD Editor", desc = "Opens the HUD editor when clicked.") { mc.setScreenAndShow(HudManager) }

    // Whole-setting profiles: e.g. "dungeons" and "kuudra".
    private val profileDrop by DropdownSetting("Profiles", false, desc = "Save and switch whole setting sets.")
    private val profileName by StringSetting("Profile Name", "dungeons", 32, "Name for Save / Load / Delete.", placeholder = "dungeons").withDependency { profileDrop }
    private val saveProfile by ActionSetting("Save Profile", desc = "Saves every module setting under this name.") {
        if (Profiles.valid(profileName)) { Profiles.save(profileName); modMessage("§aSaved profile §f$profileName§a.") }
        else modMessage("§cUse letters, digits, _ or -.")
    }.withDependency { profileDrop }
    private val savedProfiles by DynamicSelectorSetting(
        "Saved Profiles",
        options = { listOf("Default") + Profiles.list() },
        desc = "Pick a saved setting set to load it. Default resets every setting.",
    ) { name ->
        when {
            name == "Default" -> {
                for (module in ModuleManager.modules.values) for (setting in module.settings.values) setting.reset()
                ModuleManager.saveConfigurations()
                modMessage("§aReset every setting to its default.")
            }
            Profiles.load(name) -> modMessage("§aLoaded profile §f$name§a.")
            else -> modMessage("§cProfile not found.")
        }
    }.withDependency { profileDrop }
    private val deleteProfile by ActionSetting("Delete Profile", desc = "Deletes this saved setting set.") {
        if (Profiles.delete(profileName)) modMessage("§aDeleted profile §f$profileName§a.") else modMessage("§cProfile not found.")
    }.withDependency { profileDrop }


    val hypixelApiUrl by StringSetting("API url", "https://hypixel.odtheking.com/", 128, "The Hypixel API server to connect to.", placeholder = "https://hypixel.odtheking.com/").hide()
    val pvTiming by BooleanSetting("PV timing log", false, desc = "Logs profile viewer load times.").hide()
    val webSocketUrl by StringSetting("Socket URL", "wss://ws.odtheking.com/", 128, "The Websocket server to connect to.", placeholder = "wss://ws.odtheking.com/").hide()

    val devMessage by BooleanSetting("Developer Message", false, desc = "Sends development related messages to the chat.")

    init {
        on<SecretsUpdateEvent> { DungeonMap.sendSync(room) }

        on<FloorEnterEvent> {
            LocationUtils.lobbyId?.let { DungeonMap.syncSocket.connect("${webSocketUrl}$it") } ?: devMessage("Failed to connect to dungeon websocket, lobbyId is null.")
        }

        on<RoomEnterEvent> {
            if (room == null) DungeonMap.syncSocket.shutdown()
            else DungeonMap.sendSync(room)
        }

        on<LevelEvent.Load> {
            DungeonMap.syncSocket.shutdown()
        }
    }

    val dungeonCoresLogging by BooleanSetting("Core loggings", false, desc = "")

    val favoriteColors by MapSetting("Favorite Colors", mutableMapOf<Int, Color>())

    override fun onKeybind() {
        mc.setScreenAndShow(ClickGUI)
    }

    override fun onEnable() {
        mc.setScreenAndShow(ClickGUI)
        super.onEnable()
        toggle()
    }

    val panelSetting by MapSetting("Panel Data", mutableMapOf<String, PanelData>())
    data class PanelData(var x: Int, var y: Int, var extended: Boolean = true)

    fun resetPositions() {
        Category.categories.forEach { (categoryName, category) ->
            panelSetting.getOrPut(categoryName) { PanelData(0, 0) }.apply {
                x = category.x
                y = category.y
                extended = true
            }
        }
    }
}
