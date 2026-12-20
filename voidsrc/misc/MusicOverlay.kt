package com.engineerclient.misc

import com.adm.AdmMod.mc
import com.adm.clickgui.settings.RenderableSetting.Companion.withDependency
import com.adm.clickgui.settings.impl.BooleanSetting
import com.adm.clickgui.settings.impl.ColorSetting
import com.adm.clickgui.settings.impl.NumberSetting
import com.adm.features.Category
import com.adm.features.Module
import com.adm.utils.Color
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

/** Now-playing overlay: reads the Windows media session and shows the next lyrics lines. */
object MusicOverlay : Module(
    name = "Music Overlay",
    category = Category.RENDER,
    description = "Shows the song playing on your PC, with the next lines of its lyrics.",
    key = null,
) {
    private val showLyrics by BooleanSetting("Show Lyrics", true, desc = "Show the next lines of the lyrics.")
    private val lyricLines by NumberSetting("Lyrics Lines", 2, 1..4, 1, desc = "How many lyric lines to show.")
        .withDependency { showLyrics }
    // Spotify palette. Renamed settings so saved old colours don't override the theme.
    private val songColor by ColorSetting("Music Song Color", Color(255, 255, 255), desc = "Colour of the song name.")
    private val artistColor by ColorSetting("Music Artist Color", Color(179, 179, 179), desc = "Colour of the artist.")
    private val lyricsColor by ColorSetting("Music Lyrics Color", Color(179, 179, 179), desc = "Colour of the lyric lines.")
    private val currentLyricColor by ColorSetting("Music Current Line Color", Color(30, 215, 96), desc = "Colour of the line that is playing right now (Spotify green).")

    private const val POLL_MS = 1500L

    private class NowPlaying(val title: String, val artist: String, val pos: Int, val dur: Int, val playing: Boolean)

    @Volatile private var now: NowPlaying? = null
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
        now = NowPlaying(title, artist, pos, dur, playing)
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

    // Current line first (true), then the next ones (false).
    private fun nextLines(pos: Int): List<Pair<Boolean, String>> {
        val all = lyrics
        if (all.isEmpty()) return emptyList()
        val synced = all.first().first >= 0
        val start = if (!synced) 0 else all.indexOfLast { it.first <= pos }.coerceAtLeast(0)
        return all.drop(start).filter { it.second.isNotBlank() }.take(lyricLines)
            .mapIndexed { i, line -> (synced && i == 0) to line.second }
    }

    private val hud by HUD("Music Overlay", "Now playing: song, artist and the next lyrics lines.", true, 10, 10) { example ->
        val song = if (example) NowPlaying("Song Name", "Artist", 42, 180, true)
            else now?.takeIf { it.title.isNotBlank() } ?: return@HUD 0 to 0
        val font = mc.font
        // Fixed text width: long lines are cut, never grow the overlay.
        val maxText = 150
        fun fit(s: String) = if (font.width(s) <= maxText) s
            else font.plainSubstrByWidth(s, maxText - font.width("...")) + "..."
        val head = fit("♪ " + song.title + (if (song.artist.isNotBlank()) " - " + song.artist else ""))
        val lines = (if (showLyrics && !example) nextLines(song.pos)
            else if (showLyrics && example) listOf("First lyric line", "Second lyric line").take(lyricLines).mapIndexed { i, s -> (i == 0) to s }
            else emptyList())
            .map { (current, s) -> current to fit(s) }
        val width = 20 + maxOf(font.width(head), lines.maxOfOrNull { font.width(it.second) } ?: 0)
        val height = 14 + lines.size * (font.lineHeight + 1)
        // Spotify theme: near-black rounded card with a green accent edge.
        roundedRect(0, 0, width + 4, height + 4, 0xE6191414.toInt(), 5f)
        roundedRect(0, 0, 2, height + 4, 0xFF1DB954.toInt(), 2f)
        item(ItemStack(Items.MUSIC_DISC_13), 5, 3)
        text(head, 23, 4, songColor)
        var y = 16
        for ((current, line) in lines) {
            if (current) fill(18, y, 20, y + font.lineHeight - 1, 0xFF1DB954.toInt())
            text(line, 23, y, if (current) currentLyricColor else lyricsColor)
            y += font.lineHeight + 1
        }
        (width + 4) to (height + 4)
    }.withStateHash {
        val s = now ?: return@withStateHash 0L
        var h = s.title.hashCode().toLong()
        h = h * 31 + s.artist.hashCode()
        h = h * 31 + (s.pos / 2)
        h = h * 31 + lyrics.size
        h
    }
}
