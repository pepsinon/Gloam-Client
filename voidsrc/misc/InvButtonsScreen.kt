package com.engineerclient.misc

import com.adm.AdmMod.mc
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

    private val winW get() = min(520, width - 20)
    private val winH get() = min(330, height - 20)
    private val winX get() = (width - winW) / 2
    private val winY get() = (height - winH) / 2
    private val previewX get() = winX + 10
    private val previewY get() = winY + 22
    private val fieldX get() = winX + 70
    private val fieldW get() = winW - 80
    private val labelY get() = previewY + 46
    private val commandY get() = labelY + 20
    private val iconY get() = commandY + 20
    private val matchesY get() = iconY + 18
    private val buttonsY get() = winY + winH - 22

    override fun init() {
        labelBox = EditBox(font, fieldX, labelY, fieldW, 16, Component.literal("Label"))
        labelBox.setMaxLength(32)
        labelBox.value = current()?.label ?: ""
        labelBox.setResponder { t ->
            val b = current() ?: return@setResponder
            replace(b.copy(label = t))
        }
        addRenderableWidget(labelBox)

        commandBox = EditBox(font, fieldX, commandY, fieldW, 16, Component.literal("Command"))
        commandBox.setMaxLength(128)
        commandBox.value = current()?.command ?: ""
        commandBox.setResponder { t ->
            val cmd = InvButtons.normalizeCommand(t)
            error = if (cmd == null) "One command only: not empty, no newlines." else null
            if (cmd != null) current()?.let { replace(it.copy(command = cmd)) }
        }
        addRenderableWidget(commandBox)

        iconBox = EditBox(font, fieldX, iconY, fieldW, 16, Component.literal("Icon"))
        iconBox.setMaxLength(128)
        iconBox.value = current()?.icon ?: ""
        iconBox.setResponder { t ->
            iconMatches = searchIcons(t)
        }
        addRenderableWidget(iconBox)

        widget("Add", winX + 10, buttonsY, 40) { addButton() }
        widget("Remove", winX + 54, buttonsY, 50) { remove() }
        widget("Reset", winX + 108, buttonsY, 44) { resetOne() }
        widget("Reset All", winX + 156, buttonsY, 56) { list = InvButtons.DEFAULTS.toMutableList(); selected = 0; save() }
        widget("<", winX + 216, buttonsY, 20) { move(-1, 0) }
        widget(">", winX + 240, buttonsY, 20) { move(1, 0) }
        widget("Up", winX + 264, buttonsY, 30) { move(0, -1) }
        widget("Down", winX + 298, buttonsY, 38) { move(0, 1) }
        widget("Done", winX + winW - 50, buttonsY, 40) { onClose() }
    }

    private fun widget(text: String, x: Int, y: Int, w: Int, action: () -> Unit) {
        addRenderableWidget(Button.builder(Component.literal(text)) { action() }.bounds(x, y, w, 20).build())
    }

    private fun current(): InvButtons.Btn? = list.getOrNull(selected)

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
        if (other >= 0) list[other] = b.copy(row = row, pos = pos) else list[selected] = b.copy(row = row, pos = pos)
        // Keep one button per slot.
        if (other >= 0 && other != selected) {
            val moved = list[other]
            list[selected] = moved
            list[other] = b.copy(row = row, pos = pos)
        }
        val dup = list.drop(1).fold(mutableListOf(list[0])) { acc, e ->
            if (acc.any { it.row == e.row && it.pos == e.pos }) acc else acc.also { it.add(e) }
        }
        list = dup.toMutableList()
        selected = list.indexOfFirst { it.row == row && it.pos == pos }.coerceAtLeast(0)
        save()
        refreshFields()
    }

    private fun refreshFields() {
        val b = current()
        labelBox.value = b?.label ?: ""
        commandBox.value = b?.command ?: ""
        iconBox.value = b?.icon ?: ""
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
        graphics.fill(winX, winY, winX + winW, winY + winH, 0xEE15131A.toInt())
        graphics.text(font, "§lInventory Buttons", winX + 10, winY + 8, -1, false)

        // Preview: two rows of 7 slots.
        for (row in 0 until InvButtons.ROWS) {
            for (pos in 0 until InvButtons.PER_ROW) {
                val x = previewX + pos * 20
                val y = previewY + row * 22
                val index = list.indexOfFirst { it.row == row && it.pos == pos }
                graphics.fill(x, y, x + 18, y + 18, if (index == selected && index >= 0) 0x66FFFFFF else 0x44000000)
                if (index >= 0) {
                    graphics.item(InvButtons.iconStack(list[index].icon), x + 1, y + 1)
                }
            }
        }

        graphics.text(font, "Label", winX + 10, labelY + 4, -1, false)
        graphics.text(font, "Command", winX + 10, commandY + 4, -1, false)
        graphics.text(font, "Icon", winX + 10, iconY + 4, -1, false)

        error?.let { graphics.text(font, "§c$it", fieldX, commandY + 18, -1, false) }

        val matchX = winX + 10
        for ((i, id) in iconMatches.withIndex()) {
            val y = matchesY + i * 10
            val hovered = mouseX in matchX..(matchX + 200) && mouseY in y..(y + 9)
            graphics.text(font, (if (hovered) "§e" else "§7") + id, matchX, y, -1, false)
        }

        val b = current()
        if (b != null) {
            graphics.text(font, "§8Selected: §7${b.label} §8(/${b.command})", winX + 10, buttonsY - 12, -1, false)
        }
    }

    override fun mouseClicked(click: MouseButtonEvent, doubled: Boolean): Boolean {
        if (click.button() == 0) {
            // Preview slots.
            for (row in 0 until InvButtons.ROWS) for (pos in 0 until InvButtons.PER_ROW) {
                val x = previewX + pos * 20
                val y = previewY + row * 22
                if (click.x() in x.toDouble()..(x + 18).toDouble() && click.y() in y.toDouble()..(y + 18).toDouble()) {
                    val index = list.indexOfFirst { it.row == row && it.pos == pos }
                    if (index >= 0) {
                        selected = index
                        refreshFields()
                    }
                    return true
                }
            }
            // Icon matches.
            val matchX = winX + 10
            for ((i, id) in iconMatches.withIndex()) {
                val y = matchesY + i * 10
                if (click.x() in matchX.toDouble()..(matchX + 200).toDouble() && click.y() in y.toDouble()..(y + 9).toDouble()) {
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
        mc.gui.setScreen(previous)
    }
}
