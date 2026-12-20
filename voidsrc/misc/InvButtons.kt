package com.engineerclient.misc

import com.adm.AdmMod.mc
import com.adm.clickgui.settings.impl.ActionSetting
import com.adm.clickgui.settings.impl.BooleanSetting
import com.adm.clickgui.settings.impl.StringSetting
import com.adm.events.core.on
import com.adm.features.Module
import com.adm.features.ModuleManager
import com.adm.utils.sendCommand
import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.Identifier
import net.minecraft.world.inventory.InventoryMenu
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items

/**
 * Tab-style command buttons above and below the player inventory.
 * Stored as JSON in the config; edited by [InvButtonsScreen].
 */
object InvButtons : Module(
    name = "Inventory Buttons",
    category = com.adm.features.Category.SKYBLOCK,
    description = "Command buttons above and below your inventory.",
    key = null,
    toggled = true,
) {
    data class Btn(val row: Int, val pos: Int, val icon: String, val label: String, val command: String)

    const val ROWS = 5          // 0 top, 1 bottom, 2 left, 3 right, 4 crafting (inventory only)
    const val PER_ROW = 8       // top/bottom/left/right buttons
    val SLOTS = intArrayOf(PER_ROW, PER_ROW, PER_ROW, PER_ROW, 5) // row 4: 2x2 grid + result
    const val CRAFT_ROW = 4

    val DEFAULTS: List<Btn> = listOf(
        Btn(0, 0, "minecraft:experience_bottle", "Skills", "skills"),
        Btn(0, 1, "minecraft:book", "Collections", "collections"),
        Btn(0, 2, "minecraft:bone", "Pets", "pets"),
        Btn(0, 3, "minecraft:leather_chestplate", "Wardrobe", "wardrobe"),
        Btn(0, 4, "minecraft:arrow", "Quiver", "quiver"),
        Btn(0, 5, "minecraft:emerald", "Accessory Bag", "accessorybag"),
        Btn(0, 6, "minecraft:chest", "Storage", "storage"),
        Btn(1, 0, "minecraft:grass_block", "Island", "is"),
        Btn(1, 1, "minecraft:wheat", "Garden", "warp garden"),
        Btn(1, 2, "minecraft:compass", "Hub", "hub"),
        Btn(1, 3, "minecraft:wither_skeleton_skull", "Dungeon Hub", "warp dungeon_hub"),
        Btn(1, 4, "minecraft:gold_ingot", "Auction House", "ah"),
        Btn(1, 5, "minecraft:emerald_block", "Bazaar", "bz"),
        Btn(1, 6, "minecraft:crafting_table", "Crafting Table", "craft"),
    )

    private val gson = Gson()

    private val show by BooleanSetting("Show In Inventory", true, desc = "Draws the buttons over the player inventory.")
    private var data by StringSetting("Buttons", gson.toJson(defaultJson()), 16384,
        "Inventory button data, edit it in the editor.", placeholder = "").hide()
    private val customize by ActionSetting("Customize Buttons", desc = "Opens the inventory button editor.") {
        mc.execute { mc.setScreenAndShow(InvButtonsScreen(mc.gui.screen())) }
    }

    fun buttons(): List<Btn> = parse(data)

    fun save(list: List<Btn>) {
        val json = JsonArray()
        for (b in list) {
            val o = JsonObject()
            o.addProperty("row", b.row)
            o.addProperty("pos", b.pos)
            o.addProperty("icon", b.icon)
            o.addProperty("label", b.label)
            o.addProperty("command", b.command)
            json.add(o)
        }
        data = json.toString()
        ModuleManager.saveModule(this)
    }

    fun resetAll() = save(DEFAULTS)

    /** One command only: no empty input, no newlines, a single leading slash at most. */
    fun normalizeCommand(raw: String): String? {
        val t = raw.trim().removePrefix("/")
        if (t.isEmpty() || '\n' in t || '\r' in t) return null
        if (t.startsWith("/")) return null
        return t
    }

    fun iconStack(icon: String): ItemStack {
        if (icon.startsWith("head:")) {
            val value = icon.removePrefix("head:")
            val props = com.mojang.authlib.properties.PropertyMap(
                com.google.common.collect.ImmutableMultimap.of("textures", com.mojang.authlib.properties.Property("textures", value)))
            val profile = net.minecraft.world.item.component.ResolvableProfile.createResolved(
                com.mojang.authlib.GameProfile(java.util.UUID.nameUUIDFromBytes(value.toByteArray()), "_", props))
            return ItemStack(Items.PLAYER_HEAD).also { it.set(net.minecraft.core.component.DataComponents.PROFILE, profile) }
        }
        val id = Identifier.tryParse(icon) ?: return ItemStack(Items.BARRIER)
        val item = BuiltInRegistries.ITEM.getOptional(id).orElse(null) ?: return ItemStack(Items.BARRIER)
        return ItemStack(item)
    }

    private fun defaultJson(): JsonArray {
        val json = JsonArray()
        for (b in DEFAULTS) {
            val o = JsonObject()
            o.addProperty("row", b.row)
            o.addProperty("pos", b.pos)
            o.addProperty("icon", b.icon)
            o.addProperty("label", b.label)
            o.addProperty("command", b.command)
            json.add(o)
        }
        return json
    }

    private fun parse(text: String): List<Btn> = runCatching {
        val array = com.google.gson.JsonParser.parseString(text.ifBlank { "[]" }).asJsonArray
        array.mapNotNull { element ->
            runCatching {
                val o = element.asJsonObject
                val row = o.get("row").asInt
                val pos = o.get("pos").asInt
                if (row !in 0 until ROWS || pos !in 0 until SLOTS[row]) return@runCatching null
                val cmd = normalizeCommand(o.get("command").asString) ?: return@runCatching null
                Btn(row, pos, o.get("icon").asString, o.get("label").asString, cmd)
            }.getOrNull()
        }
    }.getOrDefault(emptyList())

    init {
        // Clicks through the GuiEvent bus (the same path Croesus' tooltips use).
        on<com.adm.events.GuiEvent.MouseClick> {
            val container = screen as? AbstractContainerScreen<*> ?: return@on
            if (onClick(container, x, y, button)) cancel()
        }
        // Drawn at the end of the screen's own render, so the tooltip (flushed after) stays on top.
        on<com.adm.events.GuiEvent.RenderLate> {
            if (!enabled || !show) return@on
            val container = screen as? AbstractContainerScreen<*> ?: return@on
            onRender(guiGraphics, container, mouseX, mouseY)
        }
    }

    /** Called from InvButtonsClickMixin; true = the click was a button and was handled. */
    @JvmStatic
    fun onClick(screen: AbstractContainerScreen<*>, mx: Double, my: Double, button: Int): Boolean {
        if (!enabled || !show || button != 0) return false
        val hit = hit(screen, mx, my) ?: return false
        val cmd = normalizeCommand(hit.command) ?: return false
        // Close the container first: Hypixel can drop a command sent while a menu is open.
        screen.onClose()
        mc.execute { sendCommand(cmd) }
        return true
    }

    // The 9-slot inventory area is 162 px wide; spread the top/bottom buttons across all of it.
    private const val SLOT_AREA = 162

    private fun exists(screen: AbstractContainerScreen<*>, b: Btn): Boolean =
        b.row != CRAFT_ROW || screen.menu is InventoryMenu

    private fun buttonX(screen: AbstractContainerScreen<*>, b: Btn): Int = when (b.row) {
        0, 1 -> screen.leftPos + 8 + b.pos * SLOT_AREA / PER_ROW
        2 -> screen.leftPos - 20
        3 -> screen.leftPos + screen.imageWidth + 2
        // Crafting grid and its result, like the vanilla inventory.
        else -> screen.leftPos + if (b.pos == 4) 154 else 98 + (b.pos % 2) * 18
    }

    private fun buttonY(screen: AbstractContainerScreen<*>, b: Btn): Int = when (b.row) {
        0 -> screen.topPos - 20
        1 -> screen.topPos + screen.imageHeight + 2
        2, 3 -> screen.topPos + 8 + b.pos * 18
        else -> screen.topPos + if (b.pos == 4) 28 else 18 + (b.pos / 2) * 18
    }

    private fun buttonW(b: Btn) = if (b.row <= 1) SLOT_AREA / PER_ROW else 18

    private fun hit(screen: AbstractContainerScreen<*>, mx: Double, my: Double): Btn? {
        for (b in buttons()) {
            if (!exists(screen, b)) continue
            val x = buttonX(screen, b)
            val y = buttonY(screen, b)
            if (mx >= x && mx < x + buttonW(b) && my >= y && my < y + 18) return b
        }
        return null
    }

    /** Called at the end of the container screen's render, so item tooltips draw over the buttons. */
    @JvmStatic
    fun onRender(graphics: net.minecraft.client.gui.GuiGraphicsExtractor, screen: AbstractContainerScreen<*>, mouseX: Int, mouseY: Int) {
        if (!enabled || !show) return
        val list = buttons()
        for (b in list) {
            if (!exists(screen, b)) continue
            val x = buttonX(screen, b)
            val y = buttonY(screen, b)
            graphics.item(iconStack(b.icon), x + (buttonW(b) - 16) / 2, y + 1)
        }
        val hovered = hit(screen, mouseX.toDouble(), mouseY.toDouble()) ?: return
        val tip = listOf(
            net.minecraft.network.chat.Component.literal("§b" + hovered.label),
            net.minecraft.network.chat.Component.literal("§7/" + hovered.command),
        )
        graphics.setTooltipForNextFrame(mc.font, tip, java.util.Optional.empty(), mouseX, mouseY)
    }
}
