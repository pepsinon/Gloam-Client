package com.engineerclient.misc

import com.adm.AdmMod.mc
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.components.EditBox
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.gui.screens.inventory.InventoryScreen
import net.minecraft.client.renderer.RenderPipelines
import com.adm.utils.render.roundedRect
import net.minecraft.network.chat.Component
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import javax.imageio.ImageIO

/**
 * Cape selector: drop a PNG on the screen to add it, click a cape to wear it.
 * Preview is your own player, drawn from behind, follows the mouse and zooms with +/-.
 */
class CapesScreen(private val previous: Screen?) : Screen(Component.literal("Capes")) {
    private var message: String? = null
    private var good = false
    private var highlighted = 0
    private var zoom = 80
    private lateinit var renameBox: EditBox

    private val entries get() = listOf("none") + Capes.list()
    private val listX get() = 20
    private val listY get() = 64
    private val rowH = 22
    private val visible get() = ((height - 160) / rowH).coerceIn(4, 12)

    override fun init() {
        renameBox = EditBox(font, 20, height - 56, 160, 16, Component.literal("Name"))
        renameBox.setMaxLength(32)
        addRenderableWidget(renameBox)
        var x = 190
        fun button(text: String, w: Int, action: () -> Unit) {
            addRenderableWidget(Button.builder(Component.literal(text)) { action() }.bounds(x, height - 56, w, 16).build())
            x += w + 4
        }
        button("Rename", 50) { rename() }
        button("Delete Cape", 74) { remove() }
        button("Zoom +", 54) { zoom = (zoom + 12).coerceAtMost(160) }
        button("Zoom -", 54) { zoom = (zoom - 12).coerceAtLeast(16) }
        button("Done", 40) { onClose() }
    }

    private fun currentName(): String = entries.getOrElse(highlighted) { "none" }

    private fun rename() {
        val old = currentName()
        if (old == "none") return
        val new = renameBox.value.trim().replace(Regex("[^A-Za-z0-9_-]"), "_").take(32)
        if (new.isEmpty()) return say("§cEnter a name (letters, digits, _ or -).", false)
        val from = Capes.dir.resolve("$old.png")
        val to = Capes.dir.resolve("$new.png")
        runCatching { Files.move(from, to, StandardCopyOption.REPLACE_EXISTING) }
            .onSuccess {
                if (Capes.selectedName() == old) Capes.select(new)
                say("§aRenamed to $new.", true)
            }
            .onFailure { say("§cRename failed: ${it.message}", false) }
    }

    private fun remove() {
        val name = currentName()
        if (name == "none") return
        runCatching { Files.deleteIfExists(Capes.dir.resolve("$name.png")) }
            .onSuccess {
                if (Capes.selectedName() == name) Capes.select("none")
                Capes.clear()
                say("§aRemoved $name.", true)
            }
            .onFailure { say("§cRemove failed: ${it.message}", false) }
    }

    private fun say(text: String, ok: Boolean) {
        message = text
        good = ok
    }

    // Vanilla's resource-pack drop handler is on other screens; overriding here replaces it for this screen.
    override fun onFilesDrop(paths: List<Path>) {
        for (path in paths) {
            val name = path.fileName.toString()
            if (!name.lowercase().endsWith(".png")) { say("§c$name: not a PNG.", false); continue }
            if (Files.size(path) > 2_000_000L) { say("§c$name: bigger than 2 MB.", false); continue }
            val bytes = runCatching { Files.readAllBytes(path) }.getOrNull()
            if (bytes == null || bytes.size < 8 ||
                bytes[0] != 0x89.toByte() || bytes[1] != 'P'.code.toByte() || bytes[2] != 'N'.code.toByte() || bytes[3] != 'G'.code.toByte()) {
                say("§c$name: not a real PNG.", false); continue
            }
            val image = runCatching { ImageIO.read(path.toFile()) }.getOrNull()
            if (image == null) { say("§c$name: can't be read.", false); continue }
            val w = image.width
            val h = image.height
            val valid = (w % 64 == 0 && h == w / 2) || (w == 22 && h == 17)
            if (!valid) { say("§c$name: ${w}x$h is not a cape size (64x32 or multiples, or 22x17).", false); continue }
            val target = name.removeSuffix(".png").replace(Regex("[^A-Za-z0-9_-]"), "_").take(32)
            runCatching {
                Files.createDirectories(Capes.dir)
                Files.copy(path, Capes.dir.resolve("$target.png"), StandardCopyOption.REPLACE_EXISTING)
            }.onSuccess {
                Capes.clear()
                say("§aAdded $target.", true)
            }.onFailure { say("§c$name: ${it.message}", false) }
        }
    }

    override fun extractRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, a: Float) {
        graphics.fill(0, 0, width, height, 0x99000000.toInt())
        // Sleek rounded panels behind the list and the preview.
        graphics.roundedRect(8, 52, 186, listY + visible * rowH + 8, 0xCC15131A.toInt(), 6f)
        graphics.roundedRect(width - 236, 52, width - 8, height - 70, 0xCC15131A.toInt(), 6f)
        graphics.text(font, "§lCapes", 20, 16, -1, false)
        graphics.text(font, "§7Drop a .png on this screen, click a cape to wear it.", 20, 30, -1, false)
        graphics.text(font, "§8Only you see your cape - other players don't.", 20, 42, -1, false)

        val list = entries
        for (i in 0 until minOf(list.size, visible)) {
            val name = list[i]
            val y = listY + i * rowH
            val hovered = mouseX in listX..(listX + 170) && mouseY in y..(y + 20)
            graphics.fill(listX, y, listX + 170, y + 20, if (i == highlighted) 0x6651205E else if (hovered) 0x33FFFFFF else 0x22101010)
            val tex = if (name == "none") null else Capes.texture(name)
            if (tex != null) {
                graphics.blit(RenderPipelines.GUI_TEXTURED, tex.id, listX + 2, y + 2, 0f, 0f, 16, 16, tex.width, tex.height)
            } else {
                graphics.fill(listX + 2, y + 2, listX + 18, y + 18, 0x44FFFFFF)
            }
            val worn = if (Capes.selectedName() == name) " §a✔" else ""
            // Keep long names inside the row.
            val room = 170 - 26 - font.width(worn)
            val shown = if (font.width(name) <= room) name else font.plainSubstrByWidth(name, room - font.width("...")) + "..."
            graphics.text(font, "§f$shown$worn", listX + 22, y + 6, -1, false)
        }
        if (list.size > visible) graphics.text(font, "§7scroll: ${list.size - visible} more", listX, listY + visible * rowH + 2, -1, false)

        val previewX0 = width - 232
        graphics.text(font, "§7Preview (drag to turn)", previewX0 + 6, 64, -1, false)
        val player = mc.player
        if (player != null) {
            InventoryScreen.extractEntityInInventoryFollowsMouse(
                graphics, previewX0, 76, width - 12, height - 80, zoom, 0f,
                mouseX.toFloat(), mouseY.toFloat(), player)
        }

        message?.let { graphics.text(font, it, 20, height - 74, if (good) 0xFF55FF55.toInt() else 0xFFFF5555.toInt(), false) }
    }

    override fun mouseClicked(event: net.minecraft.client.input.MouseButtonEvent, doubled: Boolean): Boolean {
        if (event.button() == 0 && event.x() in listX.toDouble()..(listX + 170).toDouble() && event.y() >= listY.toDouble()) {
            val index = ((event.y() - listY) / rowH).toInt()
            val list = entries
            if (index in 0 until minOf(list.size, visible)) {
                highlighted = index
                Capes.select(list[index])
                renameBox.value = if (list[index] == "none") "" else list[index]
                return true
            }
        }
        return super.mouseClicked(event, doubled)
    }

    override fun onClose() {
        if (previous != null) mc.setScreenAndShow(previous) else mc.gui.setScreen(null)
    }
}
