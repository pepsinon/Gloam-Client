package com.engineerclient.skyblock

import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
import net.minecraft.world.item.ItemStack

/** Remembers the contents of every storage page you have opened this session. */
object StorageCache {
    class Page(val title: String, val slots: List<ItemStack?>) {
        val items: List<ItemStack> get() = slots.filterNotNull().filter { !it.isEmpty }
    }

    private val pages = LinkedHashMap<String, Page>()
    private const val MAX_PAGES = 64

    fun all(): List<Page> = pages.values.toList()

    fun clear() = pages.clear()

    fun install() {
        ScreenEvents.AFTER_INIT.register { _, screen, _, _ ->
            if (screen !is AbstractContainerScreen<*>) return@register
            val title = screen.title.string
            if (!isStorage(title)) return@register
            ScreenEvents.remove(screen).register { closed ->
                val menu = (closed as AbstractContainerScreen<*>).menu
                val count = (menu.slots.size - 36).coerceAtLeast(0)
                if (count <= 0) return@register
                val slots = ArrayList<ItemStack?>(count)
                for (i in 0 until count) {
                    val stack = menu.slots[i].item
                    slots.add(if (stack.isEmpty) null else stack.copy())
                }
                // Key by content too: every page of the same menu (Ender Chest 1..9) used to overwrite the last.
                val key = title + "#" + slots.hashCode()
                pages[key] = Page(title, slots)
                while (pages.size > MAX_PAGES) pages.remove(pages.keys.first())
            }
        }
    }

    private fun isStorage(title: String): Boolean =
        title.contains("Ender Chest", ignoreCase = true) ||
            title.contains("Backpack", ignoreCase = true) ||
            title.contains("Storage", ignoreCase = true)
}
