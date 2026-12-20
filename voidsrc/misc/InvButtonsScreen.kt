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
import kotlin.math.max
import kotlin.math.min

/** Editor for [InvButtons]: preview of both rows, icon search, label and command fields. */
class InvButtonsScreen(private val previous: Screen?) : Screen(Component.literal("Inventory Buttons")) {
    private var list = InvButtons.buttons().toMutableList()
    private var selected = 0
    private var error: String? = null
    private var iconMatches: List<String> = emptyList()

    private lateinit var labelBox: EditBox
    private lateinit var commandBox: EditBox
    private lateinit var iconBox: EditBox

    private val winW get() = min(480, width - 20)
    private val winH get() = min(300, height - 20)
    private val winX get() = (width - winW) / 2
    private val winY get() = (height - winH) / 2
    private val cell = 20
    private val gap = 2
    private val previewX get() = winX + 44
    private val previewY get() = winY + 26
    private val fieldLabelX get() = winX + 16
    private val fieldX get() = winX + 78
    private val fieldW get() = winW - 94
    private val labelY get() = previewY + 52
    private val commandY get() = labelY + 24
    private val iconY get() = commandY + 24
    private val matchesY get() = iconY + 19
    private val buttonsY get() = winY + winH - 24

    override fun init() {
        labelBox = EditBox(font, fieldX, labelY, fieldW, 16, Component.literal("Label"))
        labelBox.setMaxLength(32)
        labelBox.value = current()?.label ?: ""
        labelBox.setResponder { t -> current()?.let { replace(it.copy(label = t)) } }
        addRenderableWidget(labelBox)

        commandBox = EditBox(font, fieldX, commandY, fieldW, 16, Component.literal("Command"))
        commandBox.setMaxLength(128)
        commandBox.value = current()?.command ?: ""
        commandBox.setResponder { t ->
            val cmd = InvButtons.normalizeCommand(t)
            error = if (cmd == null) "One command only: not empty, no newlines, one slash at most." else null
            if (cmd != null) current()?.let { replace(it.copy(command = cmd)) }
        }
        addRenderableWidget(commandBox)

        iconBox = EditBox(font, fieldX, iconY, fieldW, 16, Component.literal("Icon"))
        iconBox.setMaxLength(128)
        iconBox.value = current()?.icon ?: ""
        iconBox.setResponder { t -> iconMatches = searchIcons(t) }
        addRenderableWidget(iconBox)

        val half = winW / 2
        var x = winX + 16
        fun w(text: String, width: Int, action: () -> Unit) {
            addRenderableWidget(Button.builder(Component.literal(text)) { action() }.bounds(x, buttonsY, width, 18).build())
            x += width + 4
        }
        w("Add", 36) { addButton() }
        w("Delete", 44) { remove() }
        w("Reset", 40) { resetOne() }
        w("Reset All", 54) { list = InvButtons.DEFAULTS.toMutableList(); selected = 0; save(); refreshFields() }
        x = winX + half + 6
        w("Sel<", 30) { cycle(-1) }
        w("Sel>", 30) { cycle(1) }
        w("<", 18) { move(-1, 0) }
        w(">", 18) { move(1, 0) }
        w("Up", 26) { move(0, -1) }
        w("Down", 30) { move(0, 1) }
        w("Done", 40) { onClose() }
    }

    private fun current(): InvButtons.Btn? = list.getOrNull(selected)

    // Real widgets, so switching buttons always works even if a preview click is missed.
    private fun cycle(d: Int) {
        if (list.isEmpty()) return
        selected = ((selected + d) % list.size + list.size) % list.size
        refreshFields()
    }

    private fun replace(b: InvButtons.Btn) {
        if (selected in list.indices) {
            list[selected] = b
            save()
        }
    }

    private fun save() {
        InvButtons.save(list)
        if (selected >= list.size) selected = max(0, list.size - 1)
    }

    private fun addButton() {
        for (row in 0 until InvButtons.ROWS) for (pos in 0 until InvButtons.PER_ROW) {
            if (list.none { it.row == row && it.pos == pos }) {
                list.add(InvButtons.Btn(row, pos, "minecraft:paper", "New Button", "help"))
                selected = list.lastIndex
                save()
                refreshFields()
                return
            }
        }
    }

    private fun remove() {
        if (selected !in list.indices) return
        list.removeAt(selected)
        save()
        refreshFields()
    }

    private fun resetOne() {
        val b = current() ?: return
        val def = InvButtons.DEFAULTS.firstOrNull { it.row == b.row && it.pos == b.pos }
        replace(if (def != null) def else b.copy(icon = "minecraft:barrier", label = "Empty", command = "help"))
        refreshFields()
    }

    private fun move(dx: Int, dy: Int) {
        val b = current() ?: return
        val row = (b.row + dy).coerceIn(0, InvButtons.ROWS - 1)
        val pos = (b.pos + dx).coerceIn(0, InvButtons.PER_ROW - 1)
        if (row == b.row && pos == b.pos) return
        val other = list.indexOfFirst { it.row == row && it.pos == pos }
        if (other >= 0 && other != selected) {
            val o = list[other]
            list[other] = b.copy(row = row, pos = pos)
            list[selected] = o.copy(row = b.row, pos = b.pos)
        } else {
            list[selected] = b.copy(row = row, pos = pos)
        }
        selected = list.indexOfFirst { it.row == row && it.pos == pos }.coerceAtLeast(0)
        save()
        refreshFields()
    }

    private fun refreshFields() {
        val b = current()
        labelBox.value = b?.label ?: ""
        commandBox.value = b?.command ?: ""
        iconBox.value = b?.icon ?: ""
        iconMatches = emptyList()
        error = null
    }

    private fun searchIcons(query: String): List<String> {
        val q = query.lowercase().trim().removePrefix("minecraft:")
        if (q.isEmpty()) return emptyList()
        return BuiltInRegistries.ITEM.keySet().map { it.toString() }
            .filter { it.substringAfter(':').contains(q) }
            .sortedBy { it.length }
            .take(8)
    }

    override fun extractRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, a: Float) {
        graphics.fill(0, 0, width, height, 0x99000000.toInt())
        graphics.roundedRect(winX, winY, winX + winW, winY + winH, 0xEE15131A.toInt(), 6f)
        graphics.text(font, "§lInventory Buttons", winX + 16, winY + 8, -1, false)
        graphics.text(font, "§7Click a slot to edit it.", winX + winW - 120, winY + 8, -1, false)

        // Preview rows.
        for (row in 0 until InvButtons.ROWS) {
            graphics.text(font, if (row == 0) "§7Top" else "§7Bottom", winX + 16, previewY + row * (cell + gap) + 6, -1, false)
            for (pos in 0 until InvButtons.PER_ROW) {
                val x = previewX + pos * (cell + gap)
                val y = previewY + row * (cell + gap)
                val index = list.indexOfFirst { it.row == row && it.pos == pos }
                val hovered = mouseX in x..(x + cell) && mouseY in y..(y + cell)
                val bg = when {
                    index >= 0 && index == selected -> 0xAA51205E.toInt()
                    hovered -> 0x66FFFFFF
                    index >= 0 -> 0x55101010
                    else -> 0x33101010
                }
                graphics.fill(x, y, x + cell, y + cell, bg)
                if (index >= 0) graphics.item(InvButtons.iconStack(list[index].icon), x + 2, y + 2)
            }
        }

        graphics.text(font, "§7Label", fieldLabelX, labelY + 4, -1, false)
        graphics.text(font, "§7Command", fieldLabelX, commandY + 4, -1, false)
        graphics.text(font, "§7Icon", fieldLabelX, iconY + 4, -1, false)

        error?.let { graphics.text(font, "§c$it", fieldX, commandY + 18, -1, false) }

        for ((i, id) in iconMatches.withIndex()) {
            val y = matchesY + i * 11
            val hovered = mouseX in fieldX..(fieldX + fieldW) && mouseY in y..(y + 10)
            if (hovered) graphics.fill(fieldX, y - 1, fieldX + fieldW, y + 10, 0x55101010)
            graphics.text(font, (if (hovered) "§e" else "§7") + id, fieldX + 2, y, -1, false)
        }

        current()?.let { b ->
            graphics.text(font, "§8Selected: §7${b.label} §8(/${b.command})", winX + 16, buttonsY - 12, -1, false)
        }
        // Draws the EditBoxes and Buttons added in init(); without this they are invisible.
        super.extractRenderState(graphics, mouseX, mouseY, a)
    }

    override fun mouseClicked(click: MouseButtonEvent, doubled: Boolean): Boolean {
        if (click.button() == 0) {
            for (row in 0 until InvButtons.ROWS) for (pos in 0 until InvButtons.PER_ROW) {
                val x = previewX + pos * (cell + gap)
                val y = previewY + row * (cell + gap)
                if (click.x() in x.toDouble()..(x + cell).toDouble() && click.y() in y.toDouble()..(y + cell).toDouble()) {
                    val index = list.indexOfFirst { it.row == row && it.pos == pos }
                    if (index >= 0) {
                        selected = index
                        refreshFields()
                    }
                    return true
                }
            }
            for ((i, id) in iconMatches.withIndex()) {
                val y = matchesY + i * 11
                if (click.x() in fieldX.toDouble()..(fieldX + fieldW).toDouble() && click.y() in (y - 1).toDouble()..(y + 10).toDouble()) {
                    current()?.let { replace(it.copy(icon = id)) }
                    iconBox.value = id
                    iconMatches = emptyList()
                    return true
                }
            }
        }
        return super.mouseClicked(click, doubled)
    }

    override fun onClose() {
        if (previous != null) mc.setScreenAndShow(previous) else mc.gui.setScreen(null)
    }
}
