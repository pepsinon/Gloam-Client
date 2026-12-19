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
        MINECRAFT("Minecraft"), GLOAM("Gloam (Lato)"), BOLD("Gloam Bold");
        override fun toString() = label
    }

    private const val FONT_ID = "gloam-client:menu"
    private const val BOLD_FONT_ID = "gloam-client:menu_bold"
    private var cached: Font? = null
    private var cachedSet: Any? = null
    private var cachedChoice: MenuFont? = null

    fun get(): Font {
        val choice = ClickGUIModule.menuFont
        if (choice == MenuFont.MINECRAFT) return mc.font

        // Always ask Minecraft for the current font set. After a resource reload
        // (F3+T, joining a server) this is a brand new object, and the old one is dead.
        val set = runCatching {
            @Suppress("INVISIBLE_MEMBER", "INVISIBLE_REFERENCE")
            mc.fontManager.getFontSetRaw(Identifier.fromNamespaceAndPath("gloam-client",
                if (choice == MenuFont.BOLD) "menu_bold" else "menu"))
        }.getOrNull() ?: return mc.font

        // Only reuse the cached Font if it was built from this exact font set.
        val saved = cached
        if (saved != null && cachedChoice == choice && cachedSet === set) return saved

        val provider = object : Font.Provider {
            override fun glyphs(description: FontDescription): GlyphSource = set.source(false)
            override fun effect(): EffectGlyph = set.whiteGlyph()
        }
        val font = Font(provider)
        cached = font
        cachedSet = set
        cachedChoice = choice
        return font
    }

    fun invalidate() {
        cached = null
        cachedSet = null
        cachedChoice = null
    }
}