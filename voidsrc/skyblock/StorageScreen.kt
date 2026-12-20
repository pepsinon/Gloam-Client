package com.engineerclient.skyblock

import com.adm.AdmMod.mc
import com.adm.utils.render.roundedRect
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.EditBox
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.network.chat.Component
import net.minecraft.world.item.ItemStack
import kotlin.math.ceil
import kotlin.math.min

/**
 * Unified, searchable view of the storage pages opened this session
 * (ender chest pages, backpacks), laid out like a modern storage overlay.
 */
class StorageScreen(private val previous: Screen?) : Screen(Component.literal("Storage")) {
    private lateinit var search: EditBox
    private var page = 0
    private var query = ""

    private val winW get() = min(460, width - 20)
    private val winH get() = min(320, height - 20)
    private val winX get() = (width - winW) / 2
    private val winY get() = (height - winH) / 2
    private val tabsW = 104
    private val gridX get() = winX + tabsW + 10
    private val gridY get() = winY + 34
    private val searchY get() = winY + 10

    override fun init() {
        search = EditBox(font, gridX, searchY, winW - tabsW - 20, 16, Component.literal("Search"))
        search.setMaxLength(48)
        search.setResponder { query = it }
        addRenderableWidget(search)
    }

    private fun shown(page: StorageCache.Page): List<Pair<Int, ItemStack>> =
        page.slots.withIndex().mapNotNull { (i, s) -> if (s == null || s.isEmpty) null else i to s }
            .filter { (_, s) -> query.isBlank() || s.hoverName.string.contains(query, ignoreCase = true) }

    override fun extractRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, a: Float) {
        graphics.fill(0, 0, width, height, 0x99000000.toInt())
        graphics.roundedRect(winX, winY, winX + winW, winY + winH, 0xEE15131A.toInt(), 6f)
        graphics.roundedRect(winX + 8, winY + 8, winX + tabsW + 2, winY + winH - 8, 0x66101010, 5f)
        graphics.text(font, "§lStorage", winX + 12, winY + 12, -1, false)
        graphics.text(font, "§8Opened pages this session", winX + 12, winY + 24, -1, false)

        val pages = StorageCache.all()
        if (pages.isEmpty()) {
            graphics.text(font, "§7Open your ender chest or a backpack once.", gridX, gridY, -1, false)
            graphics.text(font, "§8Its pages are remembered while the game runs.", gridX, gridY + 11, -1, false)
        } else {
            page = page.coerceIn(0, pages.size - 1)
            for ((i, p) in pages.withIndex()) {
                val y = winY + 38 + i * 14
                if (y + 12 > winY + winH - 8) break
                val hovered = mouseX in (winX + 12)..(winX + tabsW - 4) && mouseY in y..(y + 12)
                if (i == page) graphics.roundedRect(winX + 12, y, winX + tabsW - 4, y + 12, 0xAA51205E.toInt(), 4f)
                else if (hovered) graphics.roundedRect(winX + 12, y, winX + tabsW - 4, y + 12, 0x33FFFFFF, 4f)
                val title = p.title.let { if (font.width(it) <= tabsW - 20) it else font.plainSubstrByWidth(it, tabsW - 28) + "..." }
                graphics.text(font, "§f$title", winX + 16, y + 2, -1, false)
            }

            val current = pages[page]
            val items = shown(current)
            val cols = 9
            val rows = maxOf(2, (winH - 60) / 18)
            val maxSlots = cols * rows
            var drawn = 0
            var hovered: ItemStack? = null
            for ((slot, stack) in items) {
                if (drawn >= maxSlots) break
                val x = gridX + (slot % cols) * 18
                val y = gridY + (slot / cols) * 18
                if (y + 18 > winY + winH - 10) continue
                graphics.roundedRect(x, y, x + 18, y + 18, 0x44101010, 3f)
                graphics.item(stack, x + 1, y + 1)
                if (mouseX in x..(x + 17) && mouseY in y..(y + 17)) hovered = stack
                drawn++
            }
            if (items.isEmpty()) graphics.text(font, "§8Nothing matches.", gridX, gridY, -1, false)
            graphics.text(font, "§8${items.size} items §8- ${current.title}",
                gridX, winY + winH - 18, -1, false)
            hovered?.let { graphics.setTooltipForNextFrame(font, it, mouseX, mouseY) }
        }
        super.extractRenderState(graphics, mouseX, mouseY, a)
    }

    override fun mouseClicked(event: MouseButtonEvent, doubled: Boolean): Boolean {
        val pages = StorageCache.all()
        if (event.button() == 0 && pages.isNotEmpty()) {
            for (i in pages.indices) {
                val y = winY + 38 + i * 14
                if (event.x() in (winX + 12).toDouble()..(winX + tabsW - 4).toDouble() &&
                    event.y() in y.toDouble()..(y + 12).toDouble()) {
                    page = i
                    return true
                }
            }
        }
        return super.mouseClicked(event, doubled)
    }

    override fun onClose() {
        if (previous != null) mc.setScreenAndShow(previous) else mc.gui.setScreen(null)
    }
}
