package com.engineerclient.misc

import com.adm.events.LevelEvent
import com.adm.events.core.on
import com.adm.features.impl.render.ClickGUIModule
import com.adm.utils.modMessage
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.network.chat.Component

/**
 * Warns locally (never sent to the server) about installed mods that overlap with a Gloam feature.
 * The list is plain data: add an entry without touching the logic.
 */
object ModConflicts {
    /** @param modId Fabric mod id, @param feature the Gloam feature it overlaps, @param advice one short line. */
    data class Entry(val modId: String, val feature: String, val advice: String)

    val ENTRIES: List<Entry> = listOf(
        Entry("skyblockpv", "Profile Viewer", "SkyBlockPv is already bundled inside Gloam; remove the separate jar."),
        Entry("catharsis", "Resource pack support", "Catharsis is already bundled inside Gloam; remove the separate jar."),
        Entry("font", "Interface Font", "The Font mod overrides Gloam's Interface Font setting."),
        Entry("vanillahud", "HUD caching", "VanillaHUD draws the hotbar and scoreboard itself, so HUD Caching stays off while it is installed."),
        Entry("polydium", "HUD caching", "Polydium also reworks HUD rendering; if the HUD flickers, turn off HUD Caching in Render Engine."),
        Entry("obe", "HUD caching / block entities", "OBE also optimizes HUD and block entities; overlaps with Render Engine."),
        Entry("oneconfig", "Menus / keybinds", "OneConfig also manages HUD and keybinds; disable overlapping features if things glitch."),
        Entry("overflowanimations", "Item Animations", "Both change held-item animation; disable one."),
        Entry("tooltipscroll", "Scrollable Tooltip", "Both scroll item tooltips; disable one."),
        Entry("zoomify", "Camera / zoom", "Both handle zoom; disable one."),
        Entry("packdisabler", "Pack Disabler", "Gloam's Pack Disabler turns itself off while the standalone mod is installed."),
    )

    private var shownThisSession = false

    fun install() {
        val found = ENTRIES.filter { entry ->
            // a copy nested inside our own jar is the bundled one, not a separate install
            FabricLoader.getInstance().getModContainer(entry.modId)
                .map { mod -> mod.containingMod.map { it.metadata.id != "gloam-client" }.orElse(true) }
                .orElse(false)
        }
        if (found.isEmpty()) return
        for (entry in found) {
            com.engineerclient.EngineerClient.logger.warn(
                "[gloam] conflict: mod '{}' overlaps with {}", entry.modId, entry.feature)
        }
        on<LevelEvent.Load> {
            if (shownThisSession) return@on
            shownThisSession = true
            if (!ClickGUIModule.conflictWarnings) return@on
            for (entry in found) {
                modMessage(Component.literal(
                    "§cConflict: §f${entry.modId} §7overlaps §f${entry.feature}§7. §e${entry.advice}"))
            }
        }
    }
}
