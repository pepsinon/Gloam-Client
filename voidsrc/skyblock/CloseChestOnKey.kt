package com.engineerclient.skyblock

import com.adm.clickgui.settings.RenderableSetting.Companion.withDependency
import com.adm.clickgui.settings.impl.BooleanSetting
import com.adm.clickgui.settings.impl.DropdownSetting
import com.adm.events.TickEvent
import com.adm.events.core.on
import com.adm.features.impl.dungeon.SecretClicked
import com.adm.utils.lore
import com.adm.utils.skyblock.dungeon.DungeonUtils
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
import net.minecraft.client.input.KeyEvent
import net.minecraft.world.item.ItemStack

object CloseChestOnKey {
    // Open by default so the options below are visible without searching.
    private val dropdown = DropdownSetting("Chests", true, desc = "Closing secret chests.")
    private val on = BooleanSetting("Close Chest On Key", false, desc = "Closes a secret chest when you press a movement or sneak key.").withDependency { dropdown.value }
    private val instant = BooleanSetting("Close Secret Chest Instantly", false,
        desc = "§cBan risk. §rCloses a secret chest as soon as its items arrive, unless it holds a blessing.").withDependency { dropdown.value }

    private val active get() = SecretClicked.enabled && on.value && DungeonUtils.inDungeons
    // The instant toggle itself is the gate: no module or location requirement.
    private val instantActive get() = instant.value

    private val closeOnMove = ScreenKeyboardEvents.AllowKeyPress { _, key -> !(active && isMoveKey(key) && close()) }

    // Set from the container's contents, not a timer: close 3 ticks after the first non-blessing item.
    private var closeAt = 0L
    private var keep = false
    private var watched: Screen? = null

    fun install() {
        SecretClicked.registerSetting(dropdown)
        SecretClicked.registerSetting(on)
        SecretClicked.registerSetting(instant)
        ScreenEvents.AFTER_INIT.register { _, screen, _, _ ->
            if (screen !is AbstractContainerScreen<*>) return@register
            if (!isChest(screen)) {
                // A single-chest menu (27 + 36 slots) with another title: log it once so we see the real name.
                if (instantActive && screen.menu.slots.size == 63)
                    com.engineerclient.EngineerClient.logger.info("[gloam] chest: screen '{}' not matched as chest", screen.title.string)
                return@register
            }
            com.engineerclient.EngineerClient.logger.info("[gloam] chest: screen '{}' opened (instant close {})",
                screen.title.string, if (instant.value) "on" else "off")
            closeAt = 0L
            keep = false
            if (active) ScreenKeyboardEvents.allowKeyPress(screen).register(closeOnMove)
        }
        // Reads the open chest directly: no dependency on slot-update events.
        on<TickEvent.End> {
            if (!instantActive) {
                closeAt = 0L
                keep = false
                return@on
            }
            val screen = Minecraft.getInstance().gui.screen() as? AbstractContainerScreen<*> ?: run {
                closeAt = 0L
                keep = false
                return@on
            }
            if (!isChest(screen)) return@on
            // Chest menus know their own size (rowCount * 9); other menus: everything above the 36 player slots.
            val chestSlots = (screen.menu as? net.minecraft.world.inventory.ChestMenu)?.rowCount?.times(9)
                ?: (screen.menu.slots.size - 36).coerceAtLeast(0)
            if (watched !== screen) {
                watched = screen
                com.engineerclient.EngineerClient.logger.info("[gloam] chest: watching '{}', {} slots", screen.title.string, chestSlots)
            }
            var hasItem = false
            for (i in 0 until chestSlots) {
                val stack = screen.menu.slots[i].item
                if (stack.isEmpty) continue
                hasItem = true
                if (hasBlessing(stack)) {
                    if (!keep) com.engineerclient.EngineerClient.logger.info(
                        "[gloam] secret chest: blessing found ({}), staying open", stack.hoverName.string)
                    keep = true
                }
            }
            if (!hasItem || keep) return@on
            val now = System.currentTimeMillis()
            if (closeAt == 0L) {
                closeAt = now + 150
                com.engineerclient.EngineerClient.logger.info("[gloam] secret chest: items seen, closing in 3 ticks")
            } else if (now >= closeAt) {
                closeAt = 0L
                com.engineerclient.EngineerClient.logger.info("[gloam] secret chest: closing")
                close()
            }
        }
    }

    private fun hasBlessing(stack: ItemStack): Boolean {
        if (stack.hoverName.string.contains("Blessing", ignoreCase = true)) return true
        return stack.lore.any { it.string.contains("Blessing", ignoreCase = true) }
    }

    private fun isChest(screen: Screen): Boolean =
        screen.title.string.contains("Chest", ignoreCase = true)

    private fun isMoveKey(key: KeyEvent): Boolean {
        val o = Minecraft.getInstance().options
        return o.keyUp.matches(key) || o.keyLeft.matches(key) || o.keyDown.matches(key) || o.keyRight.matches(key) || o.keyShift.matches(key)
    }

    private fun close(): Boolean {
        val mc = Minecraft.getInstance()
        mc.player?.closeContainer()
        // Some screens ignore onClose; make sure the chest screen is gone.
        if (mc.gui.screen() is AbstractContainerScreen<*>) mc.gui.setScreen(null)
        return true
    }
}
