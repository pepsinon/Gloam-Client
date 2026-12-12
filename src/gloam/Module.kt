package com.gloam

import com.gloam.hud.HUDSetting
import net.minecraft.client.Minecraft

/**
 * Base class for every Gloam module. Modules are the building blocks of the client -
 * each one is a toggleable feature with its own settings.
 */
abstract class Module(
    val name: String,
    val category: Category,
    val description: String = "",
    var enabled: Boolean = false,
    val key: Int? = null,
) {
    val mc: Minecraft get() = Minecraft.getInstance()

    /** Whether this module has a HUD widget that can be positioned/scaled */
    open val hasHUD: Boolean get() = false

    /** The HUD setting, if this module has one */
    open val hud: HUDSetting? get() = null

    /** Called when the module is enabled */
    open fun onEnable() {}

    /** Called when the module is disabled */
    open fun onDisable() {}

    /** Called every client tick while enabled */
    open fun onClientTick(mc: Minecraft) {}

    /** Called when the mod initializes */
    open fun onInitialize() {}

    fun toggle() {
        enabled = !enabled
        if (enabled) onEnable() else onDisable()
    }

    fun enable() {
        if (!enabled) {
            enabled = true
            onEnable()
        }
    }

    fun disable() {
        if (enabled) {
            enabled = false
            onDisable()
        }
    }
}

/**
 * Module categories for the ClickGUI menu.
 */
enum class Category(val displayName: String, val sortOrder: Int) {
    DUNGEONS("Dungeons", 1),
    CLEAR("Clear", 2),
    BOSSES("Bosses", 3),
    QOL("QoL", 4),
    INVENTORY("Inventory", 5),
    PERFORMANCE("Performance", 6),
    RENDERING("Rendering", 7),
    HUD_EDIT("Edit HUDs", 8);

    companion object {
        fun fromString(s: String): Category {
            return values().firstOrNull { it.displayName.equals(s, ignoreCase = true) } ?: DUNGEONS
        }
    }
}
