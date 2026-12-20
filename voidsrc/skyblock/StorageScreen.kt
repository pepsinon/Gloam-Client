package com.engineerclient.skyblock

import com.adm.AdmMod.mc
import com.adm.utils.render.roundedRect
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.EditBox
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.network.chat.Component
import net.minecraft.world.item.ItemStack
import kotlin.math.min

/**
 * Unified storage overlay: every ender chest / backpack page opened this session,
 * side by side in a scrollable panel, with a search box.
 */
class StorageScreen(private val previous: Screen?) : Screen(Component.literal("Storage")) {
    private lateinit var search: EditBox
    private var query = ""
    private var scroll = 0

    private val winW get() = min(560, width - 20)
    private val winH get() = min(360, height - 20)
    private val winX get() = (width - winW) / 2
    private val winY get() = (height - winH) / 2
    private val contentX get() = winX + 8
    private val contentY get() = winY + 30
    private val contentW get() = winW - 16
    private val contentH get() = winH - 40

    private val pageW = 9 * 18 + 8
    private val cols get() = maxOf(1, (contentW + 6) / (pageW + 6))

    override fun init() {
        search = EditBox(font, winX + winW - 150, winY + 7, 140, 16, Component.literal("Search"))
        search.setMaxLength(48)
        search.setResponder { query = it }
        addRenderableWidget(search)
    }

    private fun pageHeight(page: StorageCache.Page): Int {
        val rows = ((page.slots.size + 8) / 9).coerceAtLeast(1)
        return 14 + rows * 18 + 4
    }

    private fun shown(page: StorageCache.Page, slot: Int, stack: ItemStack): Boolean =
        query.isBlank() || stack.hoverName.string.contains(query, ignoreCase = true)

    override fun extractRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, a: Float) {
        graphics.fill(0, 0, width, height, 0x99000000.toInt())
        graphics.roundedRect(winX, winY, winX + winW, winY + winH, 0xEE15131A.toInt(), 6f)
        graphics.text(font, "§lStorage", winX + 10, winY + 10, -1, false)

        val pages = StorageCache.all()
        if (pages.isEmpty()) {
            graphics.text(font, "§7Open your ender chest or a backpack once.", contentX, contentY, -1, false)
            graphics.text(font, "§8Its pages are remembered while the game runs.", contentX, contentY + 11, -1, false)
            super.extractRenderState(graphics, mouseX, mouseY, a)
            return
        }

        // Lay pages out in a grid, scrolled as one column.
        val heights = pages.map(::pageHeight)
        val rowsOfPages = (pages.size + cols - 1) / cols
        var total = 0
        for (r in 0 until rowsOfPages) {
            var rowH = 0
            for (c in 0 until cols) {
                val i = r * cols + c
                if (i < pages.size) rowH = maxOf(rowH, heights[i])
            }
            total += rowH + 6
        }
        scroll = scroll.coerceIn(0, maxOf(0, total - contentH))

        graphics.enableScissor(contentX, contentY, contentX + contentW, contentY + contentH)
        var y = contentY - scroll
        var hovered: ItemStack? = null
        for (r in 0 until rowsOfPages) {
            var rowH = 0
            for (c in 0 until cols) {
                val i = r * cols + c
                if (i >= pages.size) continue
                val page = pages[i]
                val x = contentX + c * (pageW + 6)
                val h = heights[i]
                rowH = maxOf(rowH, h)
                if (y + h < contentY || y > contentY + contentH) continue
                graphics.roundedRect(x, y, x + pageW, y + h, 0x55101010, 3f)
                val title = page.title.let { if (font.width(it) <= pageW - 8) it else font.plainSubstrByWidth(it, pageW - 16) + "..." }
                graphics.text(font, "§7$title", x + 4, y + 3, -1, false)
                for ((slot, stack) in page.slots.withIndex()) {
                    if (stack == null || stack.isEmpty || !shown(page, slot, stack)) continue
                    val ix = x + 4 + (slot % 9) * 18
                    val iy = y + 14 + (slot / 9) * 18
                    if (iy + 18 > y + h) break
                    graphics.roundedRect(ix, iy, ix + 18, iy + 18, 0x33101010, 2f)
                    graphics.item(stack, ix + 1, iy + 1)
                    if (mouseX in ix..(ix + 17) && mouseY in iy..(iy + 17)) hovered = stack
                }
            }
            y += rowH + 6
        }
        graphics.disableScissor()

        graphics.text(font, "§8${pages.size} pages §8- scroll for more", contentX, winY + winH - 16, -1, false)
        hovered?.let { graphics.setTooltipForNextFrame(font, it, mouseX, mouseY) }
        super.extractRenderState(graphics, mouseX, mouseY, a)
    }

    override fun mouseScrolled(mx: Double, my: Double, sx: Double, sy: Double): Boolean {
        scroll -= (sy * 18).toInt()
        return true
    }

    override fun mouseClicked(event: MouseButtonEvent, doubled: Boolean): Boolean =
        super.mouseClicked(event, doubled)

    override fun onClose() {
        if (previous != null) mc.setScreenAndShow(previous) else mc.gui.setScreen(null)
    }
}
