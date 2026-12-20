package com.engineerclient.misc

import com.adm.AdmMod.mc
import com.adm.clickgui.settings.impl.ActionSetting
import com.adm.clickgui.settings.impl.StringSetting
import com.adm.features.Module
import com.mojang.blaze3d.platform.NativeImage
import net.fabricmc.fabric.api.resource.ResourceManagerHelper
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.client.renderer.entity.state.AvatarRenderState
import net.minecraft.client.renderer.texture.DynamicTexture
import net.minecraft.core.ClientAsset
import net.minecraft.resources.Identifier
import net.minecraft.server.packs.PackType
import net.minecraft.server.packs.resources.ResourceManager
import net.minecraft.world.entity.Avatar
import net.minecraft.world.entity.player.PlayerSkin
import java.nio.file.Files
import java.nio.file.Path
import java.util.Optional

/** Static capes for your own player. Client side only: other players never see them. */
object Capes : Module(
    name = "Capes",
    category = com.adm.features.Category.RENDER,
    description = "Lets you wear a cape of your own. Only you see it, not other players.",
    key = null,
) {
    private var selected by StringSetting("Selected Cape", "none", 64, "Cape file name without .png, or none. See the Capes screen.", placeholder = "none")
    private val open by ActionSetting("Open Capes", desc = "Opens the cape selector.") {
        mc.schedule { mc.setScreenAndShow(CapesScreen(mc.gui.screen())) }
    }

    val dir: Path = FabricLoader.getInstance().configDir.resolve("gloam-client").resolve("capes")

    class Loaded(val id: Identifier, val width: Int, val height: Int)

    private val textures = HashMap<String, Loaded>()

    init {
        runCatching {
            Files.createDirectories(dir)
            ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(
                object : SimpleSynchronousResourceReloadListener {
                    override fun getFabricId(): Identifier = Identifier.fromNamespaceAndPath("gloam-client", "capes")
                    override fun onResourceManagerReload(manager: ResourceManager) = clear()
                })
        }
    }

    // Textures are unregistered by a resource reload; re-register lazily afterwards.
    fun clear() = textures.clear()

    fun list(): List<String> = runCatching {
        Files.list(dir).use { s ->
            s.filter { Files.isRegularFile(it) && it.fileName.toString().lowercase().endsWith(".png") }
                .map { it.fileName.toString().removeSuffix(".png") }
                .sorted().toList()
        }
    }.getOrDefault(emptyList())

    fun selectedName(): String = selected

    fun select(name: String) {
        selected = name
    }

    fun texture(name: String): Loaded? {
        if (name == "none" || name.isBlank()) return null
        textures[name]?.let { return it }
        val file = dir.resolve("$name.png")
        if (!Files.isRegularFile(file)) return null
        return runCatching {
            Files.newInputStream(file).use { input ->
                val image = NativeImage.read(input)
                val id = Identifier.fromNamespaceAndPath("gloam-client",
                    "capes/" + name.lowercase().replace(Regex("[^a-z0-9/._-]"), "_"))
                val texture = DynamicTexture({ "gloam cape $name" }, image)
                mc.textureManager.register(id, texture)
                Loaded(id, image.width, image.height).also { textures[name] = it }
            }
        }.getOrNull()
    }

    /** Patches the local player's cape texture into the render state. */
    @JvmStatic
    fun applyTo(state: AvatarRenderState, entity: Avatar) {
        if (!enabled) return
        if (entity !== mc.player) return
        val cape = texture(selected) ?: return
        runCatching {
            val asset = ClientAsset.ResourceTexture(cape.id)
            state.skin = state.skin.with(
                PlayerSkin.Patch.create(Optional.empty(), Optional.of(asset), Optional.empty(), Optional.empty()))
            // showCape was decided from the original skin; without this the cape never draws.
            state.showCape = true
        }
    }
}
