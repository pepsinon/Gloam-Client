package com.adm.clickgui.settings.impl

import androidx.compose.runtime.*
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.JsonPrimitive
import com.adm.clickgui.GuiTheme
import com.adm.clickgui.settings.RenderableSetting
import com.adm.clickgui.settings.Saving
import com.adm.clickgui.ui.*
import com.adm.utils.Colors
import com.adm.utils.render.roundedOutline
import com.adm.utils.render.roundedRect
import com.adm.utils.ui.compose.*

/** A dropdown whose entries are read live from [options]; picking one runs [onSelect]. */
class DynamicSelectorSetting(
    name: String,
    private val options: () -> List<String>,
    desc: String,
    private val onSelect: (String) -> Unit,
) : RenderableSetting<String>(name, desc), Saving {

    override val default: String = ""
    override var value: String = ""

    @Composable
    override fun Content() {
        var open by remember { mutableStateOf(false) }
        OnDismiss { open = false }
        Column {
            SettingRow { Pill(value.ifEmpty { "Choose..." }, onClick = { open = !open }) }
            AnimatedVisibility(open) {
                Column {
                    Gap(1)
                    Column {
                        val list = options()
                        val last = list.lastIndex
                        for ((i, option) in list.withIndex()) {
                            Choice(option, i == last) {
                                value = option
                                open = false
                                onSelect(option)
                            }
                        }
                        if (list.isEmpty()) Choice("No saved profiles", true) { open = false }
                    }
                        .width(LIST_WIDTH).offset({ LIST_INSET })
                        .drawBehind { graphics -> graphics.roundedRect(x, y, right, bottom, GuiTheme.surface.rgba, GuiTheme.RADIUS) }
                    Gap(LIST_INSET)
                }.width(GuiTheme.ROW_WIDTH)
            }
        }
    }

    @Composable
    private fun Choice(option: String, last: Boolean, onPick: () -> Unit): UiNode {
        return Box().size(LIST_WIDTH, OPTION_HEIGHT).clickable(onClick = onPick).drawBehind { graphics ->
            if (!last) graphics.fill(x + SEPARATOR_INSET, bottom, right - SEPARATOR_INSET, bottom + 1, Colors.MINECRAFT_DARK_GRAY.rgba)
            if (Pointer.isOver(x, y, width, height)) graphics.roundedOutline(x, y, right, bottom + 1, GuiTheme.accent.rgba, 1.5f, GuiTheme.RADIUS)
            graphics.textCentered(option, x, y, right, bottom)
        }
    }

    override fun write(gson: Gson): JsonElement = JsonPrimitive(value)

    override fun read(element: JsonElement, gson: Gson) {
        element.asString?.let { value = it }
    }

    private companion object {
        const val LIST_INSET = 6
        const val OPTION_HEIGHT = 15
        const val SEPARATOR_INSET = 3
        val LIST_WIDTH: Int get() = GuiTheme.ROW_WIDTH - LIST_INSET * 2
    }
}
