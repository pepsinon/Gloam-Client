package com.engineerclient.misc

import com.adm.AdmMod.mc
import com.adm.clickgui.settings.RenderableSetting.Companion.withDependency
import com.adm.clickgui.settings.impl.BooleanSetting
import com.adm.clickgui.settings.impl.ColorSetting
import com.adm.clickgui.settings.impl.NumberSetting
import com.adm.clickgui.settings.impl.SelectorSetting
import com.adm.features.Category
import com.adm.features.Module
import com.adm.utils.Color
import com.adm.utils.Color.Companion.withAlpha
import com.adm.utils.render.roundedRect
import com.adm.utils.render.text
import com.google.gson.JsonParser
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import java.io.BufferedReader
import java.io.BufferedWriter
import java.net.URI
import java.net.URLEncoder
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.Path
import java.time.Duration
import java.util.Locale

/** Now-playing overlay: Windows media session + next lyrics, styled like a music player card. */
object MusicOverlay : Module(
    name = "Music Overlay",
    category = Category.RENDER,
    description = "Shows the song playing on your PC, with the next lines of its lyrics.",
    key = null,
) {
    private enum class CornerStyle(private val label: String) {
        ROUND("Round"), SHARP("Sharp");
        override fun toString() = label
    }

    private val showLyrics by BooleanSetting("Show Lyrics", true, desc = "Show the next lines of the lyrics.")
    private val lyricLines by NumberSetting("Lyrics Lines", 2, 1..4, 1, desc = "How many lyric lines to show.")
        .withDependency { showLyrics }
    private val lyricsOffset by NumberSetting("Lyrics Offset", 0.0, -10.0..10.0, 0.5, desc = "Seconds to shift the lyrics (positive = earlier) if they run late or early.", unit = "s")
        .withDependency { showLyrics }
    private val cornerStyle by SelectorSetting("Overlay Corners", CornerStyle.ROUND, desc = "Round or sharp corners of the card.")
    private val background by ColorSetting("Overlay Background", Color(22, 22, 30), desc = "Background colour of the card.")
    private val backgroundOpacity by NumberSetting("Overlay Opacity", 70, 0..100, 5, desc = "How solid the background is.", unit = "%")
    private val songColor by ColorSetting("Music Song Color", Color(255, 255, 255), desc = "Colour of the song name.")
    private val artistColor by ColorSetting("Music Artist Color", Color(179, 179, 179), desc = "Colour of the artist and times.")
    private val lyricsColor by ColorSetting("Music Lyrics Color", Color(200, 200, 200), desc = "Colour of the lyric lines.")
    private val currentLyricColor by ColorSetting("Music Current Word Color", Color(30, 215, 96), desc = "Colour of the word being sung right now.")

    private const val POLL_MS = 1500L
    private const val W = 180
    private const val ART = 22
    private const val TEXT_X = 32

    private class NowPlaying(val title: String, val artist: String, val pos: Int, val dur: Int, val playing: Boolean)

    @Volatile private var now: NowPlaying? = null
    @Volatile private var polledAt = 0L
    // Displayed position: interpolated between polls and never goes backwards within a song.
    private var shownPos = 0.0
    @Volatile private var lyrics: List<Pair<Double, String>> = emptyList()
    @Volatile private var lyricsFor = ""

    private var proc: Process? = null
    private var writer: BufferedWriter? = null
    private var reader: BufferedReader? = null
    private var lastPoll = 0L
    private val http: HttpClient by lazy {
        HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).connectTimeout(Duration.ofSeconds(10)).build()
    }

    private val script: Path = FabricLoader.getInstance().configDir.resolve("gloam-client").resolve("music.ps1")
    // Same stack each frame: a new one would churn the retained HUD cache.
    // Lazy: an ItemStack at class-init time runs before item components are bound.
    private val disc by lazy { ItemStack(Items.MUSIC_DISC_13) }

    init {
        Thread(::loop, "gloam-music").apply { isDaemon = true }.start()
    }

    private fun loop() {
        while (true) {
            try {
                if (!enabled) {
                    stopProcess()
                    Thread.sleep(1000)
                    continue
                }
                ensureProcess()
                if (System.currentTimeMillis() - lastPoll >= POLL_MS) {
                    lastPoll = System.currentTimeMillis()
                    poll()
                }
            } catch (t: Throwable) {
                stopProcess()
            }
            Thread.sleep(100)
        }
    }

    private fun ensureProcess() {
        if (proc?.isAlive == true) return
        Files.createDirectories(script.parent)
        if (!Files.isRegularFile(script)) {
            MusicOverlay::class.java.getResourceAsStream("/assets/gloam-client/music.ps1")?.use { input ->
                Files.newOutputStream(script).use { input.copyTo(it) }
            } ?: return
        }
        val p = ProcessBuilder("powershell.exe", "-NoProfile", "-ExecutionPolicy", "Bypass", "-File", script.toString())
            .redirectErrorStream(false)
            .start()
        proc = p
        writer = p.outputStream.bufferedWriter(StandardCharsets.UTF_8)
        reader = p.inputStream.bufferedReader(StandardCharsets.UTF_8)
    }

    private fun stopProcess() {
        runCatching { writer?.close() }
        runCatching { proc?.destroy() }
        proc = null
        writer = null
        reader = null
    }

    private fun poll() {
        val w = writer ?: return
        val r = reader ?: return
        w.write("poll\n")
        w.flush()
        var title = ""
        var artist = ""
        var pos = 0
        var dur = 0
        var playing = false
        var any = false
        while (true) {
            val line = r.readLine() ?: run { stopProcess(); return }
            if (line == "END") break
            any = true
            when {
                line.startsWith("TITLE:") -> title = line.removePrefix("TITLE:")
                line.startsWith("ARTIST:") -> artist = line.removePrefix("ARTIST:")
                line.startsWith("POS:") -> pos = line.removePrefix("POS:").toIntOrNull() ?: 0
                line.startsWith("DUR:") -> dur = line.removePrefix("DUR:").toIntOrNull() ?: 0
                line.startsWith("STATUS:") -> playing = line.removePrefix("STATUS:").contains("Playing")
            }
        }
        if (!any || title.isBlank()) {
            now = null
            return
        }
        if (title != now?.title) shownPos = pos.toDouble()
        now = NowPlaying(title, artist, pos, dur, playing)
        polledAt = System.currentTimeMillis()
        if (title != lyricsFor) fetchLyrics(title, artist)
    }

    private fun fetchLyrics(title: String, artist: String) {
        lyricsFor = title
        lyrics = emptyList()
        runCatching {
            val track = URLEncoder.encode(title, StandardCharsets.UTF_8)
            val who = URLEncoder.encode(artist, StandardCharsets.UTF_8)
            val request = HttpRequest.newBuilder(URI.create("https://lrclib.net/api/get?artist_name=$who&track_name=$track"))
                .header("User-Agent", "GloamClient (https://github.com/pepsinon/Gloam-Client)")
                .timeout(Duration.ofSeconds(10)).GET().build()
            val response = http.send(request, HttpResponse.BodyHandlers.ofString())
            if (response.statusCode() != 200) return@runCatching
            val object1 = JsonParser.parseString(response.body()).asJsonObject
            val synced = object1.get("syncedLyrics")?.takeIf { !it.isJsonNull }?.asString
            val plain = object1.get("plainLyrics")?.takeIf { !it.isJsonNull }?.asString
            lyrics = when {
                synced != null -> parseLrc(synced)
                plain != null -> plain.lines().map { -1.0 to it }
                else -> emptyList()
            }
        }
    }

    private val lrcLine = Regex("""\[(\d+):(\d+(?:\.\d+)?)](.*)""")

    private fun parseLrc(text: String): List<Pair<Double, String>> = text.lines().mapNotNull { line ->
        val m = lrcLine.find(line) ?: return@mapNotNull null
        val at = m.groupValues[1].toInt() * 60 + m.groupValues[2].toDouble()
        at to m.groupValues[3].trim()
    }.filter { it.second.isNotEmpty() }

    private fun smooth(s: NowPlaying): Double {
        if (!s.playing || polledAt <= 0L) {
            shownPos = s.pos.toDouble()
            return shownPos
        }
        val estimate = s.pos + (System.currentTimeMillis() - polledAt) / 1000.0
        // The poll reports whole seconds, so a new poll can be behind the interpolated value: keep the max.
        if (estimate > shownPos) shownPos = estimate
        return shownPos
    }

    private class Lyric(val current: Boolean, val text: String, val fraction: Float)

    // Current line first, with how far into it the song is (for the word highlight).
    private fun nextLines(pos: Double): List<Lyric> {
        val all = lyrics
        if (all.isEmpty()) return emptyList()
        if (all.first().first < 0) return all.filter { it.second.isNotBlank() }.take(lyricLines).map { Lyric(false, it.second, 0f) }
        val idx = all.indexOfLast { it.first <= pos }.coerceAtLeast(0)
        val start = all[idx].first
        val end = all.getOrNull(idx + 1)?.first ?: (start + 3.0)
        val fraction = if (end > start) ((pos - start) / (end - start)).toFloat().coerceIn(0f, 1f) else 0f
        return all.drop(idx).filter { it.second.isNotBlank() }.take(lyricLines)
            .mapIndexed { i, line -> Lyric(i == 0, line.second, if (i == 0) fraction else 0f) }
    }

    private fun time(seconds: Int): String {
        val s = seconds.coerceAtLeast(0)
        return String.format(Locale.ROOT, "%d:%02d", s / 60, s % 60)
    }

    private fun net.minecraft.client.gui.GuiGraphicsExtractor.drawWords(line: String, x: Int, y: Int, fraction: Float) {
        val words = line.split(' ')
        if (words.isEmpty()) return
        val at = (fraction * words.size).toInt().coerceIn(0, words.size - 1)
        var cx = x
        val space = mc.font.width(" ")
        for ((i, word) in words.withIndex()) {
            text(word, cx, y, if (i == at) currentLyricColor else lyricsColor)
            cx += mc.font.width(word) + space
        }
    }

    private val hud by HUD("Music Overlay", "Now playing: song, artist, progress and the next lyrics.", true, 10, 10) { example ->
        val song = if (example) NowPlaying("Song Name", "Artist", 116, 186, true)
            else now?.takeIf { it.title.isNotBlank() } ?: return@HUD 0 to 0
        // Smooth: interpolate between the 1.5 s polls instead of freezing the position.
        val posNow = if (example) song.pos.toDouble() else smooth(song)
        val font = mc.font
        val maxText = W - TEXT_X - 6
        fun fit(s: String) = if (font.width(s) <= maxText) s
            else font.plainSubstrByWidth(s, maxText - font.width("...")) + "..."

        val lines = if (showLyrics && !example) nextLines(posNow + lyricsOffset)
            else if (showLyrics && example) listOf(Lyric(true, "First lyric line", 0.5f), Lyric(false, "Second lyric line", 0f)).take(lyricLines)
            else emptyList()
        val height = 40 + lines.size * (font.lineHeight + 1) + 2

        val bg = background.withAlpha(backgroundOpacity / 100f).rgba
        if (cornerStyle == CornerStyle.ROUND) roundedRect(0, 0, W, height, bg, 5f) else fill(0, 0, W, height, bg)

        // Album art square (item icon stands in for the cover image).
        fill(4, 4, 4 + ART, 4 + ART, 0x55101010)
        item(disc, 4 + (ART - 16) / 2, 4 + (ART - 16) / 2)

        text(fit(song.title), TEXT_X, 4, songColor)
        text(fit(song.artist), TEXT_X, 4 + font.lineHeight + 1, artistColor)

        // Progress bar with elapsed / total time.
        val barY = 26
        fill(TEXT_X, barY, W - 4, barY + 1, 0x66FFFFFF)
        if (song.dur > 0) {
            val done = TEXT_X + ((W - 4 - TEXT_X) * posNow.toFloat() / song.dur.toFloat()).toInt().coerceIn(0, W - 4 - TEXT_X)
            fill(TEXT_X, barY, done, barY + 1, 0xFFFFFFFF.toInt())
        }
        text(time(posNow.toInt()), TEXT_X, barY + 3, artistColor)
        val total = time(song.dur)
        text(total, W - 4 - font.width(total), barY + 3, artistColor)

        var y = 40
        for (l in lines) {
            if (l.current) drawWords(fit(l.text), TEXT_X, y, l.fraction)
            else text(fit(l.text), TEXT_X, y, lyricsColor)
            y += font.lineHeight + 1
        }
        W to height
    }.withStateHash {
        val s = now ?: return@withStateHash 0L
        var h = s.title.hashCode().toLong()
        h = h * 31 + s.artist.hashCode()
        h = h * 31 + (if (s.playing && polledAt > 0L) ((s.pos + (System.currentTimeMillis() - polledAt) / 1000.0) * 4).toInt() else s.pos * 4)
        h = h * 31 + lyrics.size
        h
    }
}
