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
    private val dropdown = DropdownSetting("Chests", desc = "Closing secret chests.")
    private val on = BooleanSetting("Close Chest On Key", false, desc = "Closes a secret chest when you press a movement or sneak key.").withDependency { dropdown.value }
    private val instant = BooleanSetting("Close Secret Chest Instantly", false,
        desc = "§cBan risk. §rCloses a secret chest a moment after it opens, unless it holds a blessing.").withDependency { dropdown.value }

    private val active get() = SecretClicked.enabled && on.value && DungeonUtils.inDungeons
    private val instantActive get() = SecretClicked.enabled && instant.value && DungeonUtils.inDungeons

    private val closeOnMove = ScreenKeyboardEvents.AllowKeyPress { _, key -> !(active && isMoveKey(key) && close()) }

    private var pending: AbstractContainerScreen<*>? = null
    private var closeAt = 0L

    fun install() {
        SecretClicked.registerSetting(dropdown)
        SecretClicked.registerSetting(on)
        SecretClicked.registerSetting(instant)
        ScreenEvents.AFTER_INIT.register { _, screen, _, _ ->
            if (screen !is AbstractContainerScreen<*> || !isChest(screen)) return@register
            if (active) ScreenKeyboardEvents.allowKeyPress(screen).register(closeOnMove)
            if (instantActive) {
                pending = screen
                // Let the server fill the slots first.
                closeAt = System.currentTimeMillis() + 250
            }
        }
        on<TickEvent.End> {
            val screen = pending ?: return@on
            if (Minecraft.getInstance().gui.screen() !== screen) {
                pending = null
                return@on
            }
            if (System.currentTimeMillis() < closeAt) return@on
            pending = null
            if (hasBlessing(screen)) return@on
            close()
        }
    }

    private fun hasBlessing(screen: AbstractContainerScreen<*>): Boolean {
        for (slot in screen.menu.slots) {
            val stack: ItemStack = slot.item
            if (stack.isEmpty) continue
            if (stack.hoverName.string.contains("Blessing", ignoreCase = true)) return true
            if (stack.lore.any { it.string.contains("Blessing", ignoreCase = true) }) return true
        }
        return false
    }

    private fun isChest(screen: Screen): Boolean {
        val title = screen.title.string
        return title == "Chest" || title == "Large Chest"
    }

    private fun isMoveKey(key: KeyEvent): Boolean {
        val o = Minecraft.getInstance().options
        return o.keyUp.matches(key) || o.keyLeft.matches(key) || o.keyDown.matches(key) || o.keyRight.matches(key) || o.keyShift.matches(key)
    }

    private fun close(): Boolean {
        Minecraft.getInstance().player?.closeContainer()
        return true
    }
}
