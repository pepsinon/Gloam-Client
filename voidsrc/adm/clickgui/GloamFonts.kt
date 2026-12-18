package com.adm.clickgui

import com.adm.AdmMod.mc
import com.adm.features.impl.render.ClickGUIModule
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GlyphSource
import net.minecraft.client.gui.font.glyphs.EffectGlyph
import net.minecraft.network.chat.FontDescription
import net.minecraft.resources.Identifier

/** Font used by Gloam's click GUI. The bundled font is defined in assets/gloam-client/font/menu.json. */
object GloamFonts {
    enum class MenuFont(private val label: String) {
        MINECRAFT("Minecraft"), GLOAM("Gloam (Lato)");
        override fun toString() = label
    }

    private const val FONT_ID = "gloam-client:menu"
    private var cached: Font? = null
    private var cachedChoice: MenuFont? = null

    fun get(): Font {
        val choice = ClickGUIModule.menuFont
        if (choice == MenuFont.MINECRAFT) return mc.font
        if (cached != null && cachedChoice == choice) return cached!!
        val set = runCatching {
            @Suppress("INVISIBLE_MEMBER", "INVISIBLE_REFERENCE")
            mc.fontManager.getFontSetRaw(Identifier.fromNamespaceAndPath("gloam-client", "menu"))
        }.getOrNull() ?: return mc.font
        if (set == null) return mc.font
        val provider = object : Font.Provider {
            override fun glyphs(description: FontDescription): GlyphSource = set.source(false)
            override fun effect(): EffectGlyph = set.whiteGlyph()
        }
        cached = Font(provider)
        cachedChoice = choice
        return cached!!
    }

    fun invalidate() {
        cached = null
        cachedChoice = null
    }
}
