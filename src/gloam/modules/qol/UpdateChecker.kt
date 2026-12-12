package com.gloam.modules.qol

import com.gloam.*
import com.gloam.GloamClient
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.minecraft.client.Minecraft
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse

class UpdateChecker : Module("Update Checker", Category.QOL, "Checks for new Gloam versions on GitHub.", true) {

    override val hasHUD: Boolean get() = false

    private var checked = false
    private var updateAvailable = false
    private var latestVersion = ""

    init {
        ClientTickEvents.END_CLIENT_TICK.register { mc ->
            if (!enabled || checked) return@register
            checked = true

            // Check for updates asynchronously
            java.lang.Thread {
                try {
                    val client = HttpClient.newBuilder()
                        .connectTimeout(java.time.Duration.ofSeconds(10))
                        .build()
                    val request = HttpRequest.newBuilder()
                        .uri(URI.create("https://api.github.com/repos/pepsinon/Gloam-Client/releases/latest"))
                        .header("Accept", "application/vnd.github.v3+json")
                        .GET()
                        .build()
                    val response = client.send(request, HttpResponse.BodyHandlers.ofString())
                    if (response.statusCode() == 200) {
                        val json = com.google.gson.JsonParser.parseString(response.body()).asJsonObject
                        latestVersion = json.get("tag_name").asString
                        if (latestVersion != GloamClient.VERSION) {
                            updateAvailable = true
                        }
                    }
                } catch (e: Exception) {
                    // Silently fail - update check is optional
                }
            }.start()
        }
    }

    override fun onEnable() {}
    override fun onDisable() {}

    fun isUpdateAvailable(): Boolean = updateAvailable
    fun getLatestVersion(): String = latestVersion
}
