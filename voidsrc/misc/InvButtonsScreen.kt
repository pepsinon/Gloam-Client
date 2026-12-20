package com.engineerclient.misc

import com.adm.AdmMod.mc
import com.adm.utils.render.roundedRect
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.components.EditBox
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.network.chat.Component
import net.minecraft.world.item.ItemStack
import kotlin.math.min

/**
 * Inventory-button editor: your inventory is drawn in the middle with the button
 * positions as cubes above and below it. Click a cube to edit that button.
 */
class InvButtonsScreen(private val previous: Screen?) : Screen(Component.literal("Inventory Buttons")) {
    private companion object {
        const val CLOSED = -3
        const val NEW = -2
    }

    private var list = InvButtons.buttons().toMutableList()
    private var editing = CLOSED    // CLOSED, NEW, or an index in list
    private var editRow = 0
    private var editPos = 0
    private var error: String? = null
    private var iconMatches: List<String> = emptyList()

    private lateinit var commandBox: EditBox
    private lateinit var iconBox: EditBox

    private val winW get() = min(240, width - 20)
    private val winH get() = min(250, height - 20)
    private val winX get() = (width - winW) / 2
    private val winY get() = (height - winH) / 2
    private val cell = 18
    private val invW get() = 9 * cell + 8 * 1
    private val invX get() = winX + (winW - invW) / 2
    private val topY get() = winY + 24
    private val invY get() = topY + cell + 8
    private val bottomY get() = invY + 4 * (cell + 1) + 8
    private val cubeGap get() = (invW - InvButtons.PER_ROW * cell) / (InvButtons.PER_ROW - 1)

    private val modalW = 240
    private val modalH = 176
    private val modalX get() = (width - modalW) / 2
    private val modalY get() = (height - modalH) / 2

    private fun modalOpen() = editing != CLOSED

    override fun init() {
        if (modalOpen()) {
            iconBox = EditBox(font, modalX + 12, modalY + 66, modalW - 24, 16, Component.literal("Icon"))
            iconBox.setMaxLength(128)
            iconBox.value = if (editing >= 0) list[editing].icon else ""
            iconBox.setResponder { t -> iconMatches = searchIcons(t) }
            addRenderableWidget(iconBox)

            commandBox = EditBox(font, modalX + 12, modalY + 88, modalW - 24, 16, Component.literal("Command"))
            commandBox.setMaxLength(128)
            commandBox.value = if (editing >= 0) list[editing].command else ""
            commandBox.setResponder { t ->
                error = if (InvButtons.normalizeCommand(t) == null) "One command only: not empty, no newlines." else null
            }
            addRenderableWidget(commandBox)

            addRenderableWidget(Button.builder(Component.literal("Save")) { saveEdit() }
                .bounds(modalX + 12, modalY + modalH - 26, 66, 18).build())
            addRenderableWidget(Button.builder(Component.literal("Delete")) { deleteEdit() }
                .bounds(modalX + 84, modalY + modalH - 26, 66, 18).build())
            addRenderableWidget(Button.builder(Component.literal("Cancel")) { closeEdit() }
                .bounds(modalX + 156, modalY + modalH - 26, 72, 18).build())
        } else {
            addRenderableWidget(Button.builder(Component.literal("Done")) { onClose() }
                .bounds(winX + winW - 60, winY + winH - 26, 50, 18).build())
            addRenderableWidget(Button.builder(Component.literal("Reset All")) {
                list = InvButtons.DEFAULTS.toMutableList(); InvButtons.save(list)
            }.bounds(winX + 10, winY + winH - 26, 64, 18).build())
        }
    }

    private fun openEdit(index: Int) {
        editing = index
        editRow = list[index].row
        editPos = list[index].pos
        error = null
        iconMatches = emptyList()
        clearWidgets(); init()
    }

    private fun openNew(row: Int, pos: Int) {
        editing = NEW
        editRow = row
        editPos = pos
        error = null
        iconMatches = emptyList()
        clearWidgets(); init()
    }

    private fun closeEdit() {
        editing = CLOSED
        error = null
        iconMatches = emptyList()
        clearWidgets(); init()
    }

    private fun saveEdit() {
        val command = InvButtons.normalizeCommand(commandBox.value) ?: run {
            error = "One command only: not empty, no newlines."
            return
        }
        val icon = iconBox.value.trim().ifEmpty { "minecraft:paper" }
        // No label field: the command is the label.
        val btn = InvButtons.Btn(editRow, editPos, icon, command, command)
        if (editing >= 0) list[editing] = btn
        else if (list.none { it.row == editRow && it.pos == editPos }) list.add(btn)
        InvButtons.save(list)
        closeEdit()
    }

    private fun deleteEdit() {
        if (editing >= 0) {
            list.removeAt(editing)
            InvButtons.save(list)
        }
        closeEdit()
    }

    private fun searchIcons(query: String): List<String> {
        val q = query.lowercase().trim().removePrefix("minecraft:")
        if (q.isEmpty()) return emptyList()
        return BuiltInRegistries.ITEM.keySet().map { it.toString() }
            .filter { it.substringAfter(':').contains(q) }
            .sortedBy { it.length }
            .take(4)
    }

    private fun invStack(row: Int, col: Int): ItemStack? {
        val player = mc.player ?: return null
        val slot = if (row < 3) 9 + row * 9 + col else col
        return player.inventory.getItem(slot).takeIf { !it.isEmpty }
    }

    override fun extractRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, a: Float) {
        graphics.fill(0, 0, width, height, 0x99000000.toInt())
        graphics.roundedRect(winX, winY, winX + winW, winY + winH, 0xEE15131A.toInt(), 6f)
        graphics.text(font, "§lInventory Buttons", winX + 10, winY + 8, -1, false)

        // Your inventory in the middle.
        for (row in 0 until 4) for (col in 0 until 9) {
            val x = invX + col * (cell + 1)
            val y = invY + row * (cell + 1)
            graphics.roundedRect(x, y, x + cell, y + cell, 0x44101010, 2f)
            invStack(row, col)?.let { graphics.item(it, x + 1, y + 1) }
        }

        // Button cubes above and below.
        for (row in 0 until InvButtons.ROWS) for (pos in 0 until InvButtons.PER_ROW) {
            val x = invX + pos * (cell + cubeGap)
            val y = if (row == 0) topY else bottomY
            val index = list.indexOfFirst { it.row == row && it.pos == pos }
            val hovered = mouseX in x..(x + cell) && mouseY in y..(y + cell)
            graphics.roundedRect(x, y, x + cell, y + cell, when {
                hovered -> 0x66FFFFFF
                index >= 0 -> 0x55101010
                else -> 0x33101010
            }, 3f)
            if (index >= 0) graphics.item(InvButtons.iconStack(list[index].icon), x + 1, y + 1)
        }

        if (modalOpen()) {
            graphics.fill(0, 0, width, height, 0x66000000)
            graphics.roundedRect(modalX, modalY, modalX + modalW, modalY + modalH, 0xEE15131A.toInt(), 6f)
            graphics.roundedRect(modalX, modalY, modalX + modalW, modalY + 30, 0xAA51205E.toInt(), 6f)
            graphics.text(font, "§lEdit Button", modalX + 12, modalY + 10, -1, false)
            graphics.roundedRect(modalX + modalW / 2 - 12, modalY + 34, modalX + modalW / 2 + 12, modalY + 58, 0x55101010, 3f)
            graphics.item(InvButtons.iconStack(iconBox.value.trim().ifEmpty { "minecraft:paper" }), modalX + modalW / 2 - 8, modalY + 38)
            graphics.text(font, "§7Icon", modalX + 12, modalY + 56, -1, false)
            graphics.text(font, "§7Command", modalX + 12, modalY + 78, -1, false)
            error?.let { graphics.text(font, "§c$it", modalX + 12, modalY + 108, -1, false) }
            for ((i, id) in iconMatches.withIndex()) {
                graphics.text(font, "§7$id", modalX + 14, modalY + 110 + i * 11, -1, false)
            }
        }
        super.extractRenderState(graphics, mouseX, mouseY, a)
    }

    override fun mouseClicked(event: MouseButtonEvent, doubled: Boolean): Boolean {
        if (event.button() == 0 && !modalOpen()) {
            for (row in 0 until InvButtons.ROWS) for (pos in 0 until InvButtons.PER_ROW) {
                val x = invX + pos * (cell + cubeGap)
                val y = if (row == 0) topY else bottomY
                if (event.x() in x.toDouble()..(x + cell).toDouble() && event.y() in y.toDouble()..(y + cell).toDouble()) {
                    val index = list.indexOfFirst { it.row == row && it.pos == pos }
                    if (index >= 0) openEdit(index) else openNew(row, pos)
                    return true
                }
            }
        }
        if (event.button() == 0 && modalOpen()) {
            for ((i, id) in iconMatches.withIndex()) {
                val y = modalY + 110 + i * 11
                if (event.x() in (modalX + 14).toDouble()..(modalX + modalW - 12).toDouble() &&
                    event.y() in y.toDouble()..(y + 10).toDouble()) {
                    iconBox.value = id
                    iconMatches = emptyList()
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
