package com.gloam

import com.gloam.commands.CommandHandler
import com.gloam.hud.HUDRenderer
import com.gloam.modules.dungeons.*
import com.gloam.modules.clear.*
import com.gloam.modules.bosses.*
import com.gloam.modules.qol.*
import com.gloam.modules.inventory.*
import com.gloam.modules.performance.*
import com.gloam.modules.rendering.*
import net.fabricmc.api.ClientModInitializer
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.fabricmc.fabric.api.client.keybinding.KeyBinding
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback
import net.minecraft.client.option.KeyBinding
import net.minecraft.client.util.InputUtil
import org.lwjgl.glfw.GLFW

object GloamClient : ClientModInitializer {

    const val VERSION = "26.3.0"
    val COMMANDS = listOf("gloam", "GLOAM", "gloamclient", "gc", "gm")
    val PREFIX = "§8[§7Gloam§8]"

    val MODULES: List<Module> by lazy {
        listOf(
            // Dungeons
            DungeonMap(), LeapMenu(), DungeonSplits(), Highlights(), BossBar(), LividSolver(), TerracottaTimer(),
            // Clear
            ClearMap(), MapInfo(), SecretWaypoints(), PuzzleSolvers(), DoorHighlight(), BloodCamp(),
            // Bosses
            Terminals(), Devices(), MelodyMessage(), SprintBoots(), BossTimers(),
            // QoL
            EtherwarpOutline(), GyroOutline(), CommandKeybinds(), AutoSprint(), AutoJoinSkyblock(), UpdateChecker(),
            // Inventory
            TooltipScroll(), ItemLocking(), ItemBinds(),
            // Performance
            FPSTPSPingHUD(), PerformanceOptimizations(),
            // Rendering
            BlockOverlay(), ItemAnimations(), Particles(), Sounds(), Camera(), PackDisabler()
        )
    }

    // GUI keybind (Right Shift by default)
    val guiKey = KeyBinding(
        "key.gloam.gui",
        InputUtil.Type.KEYSYM,
        GLFW.GLFW_KEY_RIGHT_SHIFT,
        "category.gloam"
    )

    override fun onInitializeClient() {
        com.gloam.utils.Logger.info("[Gloam] Initializing Gloam Client v$VERSION")

        ModuleManager.registerModules(*MODULES.toTypedArray())

        // Register HUD renderer with Fabric
        HudRenderCallback.EVENT.register(HUDRenderer)

        // Register commands
        CommandHandler.register()

        // Register keybind
        net.fabricmc.fabric.api.client.keybinding.KeyBindingRegistryHelper.registerKeyBinding(guiKey)

        ClientTickEvents.END_CLIENT_TICK.register { mc ->
            // Toggle GUI on key press
            if (guiKey.wasPressed()) {
                if (ClickGUI.isOpen) ClickGUI.close() else ClickGUI.open()
            }

            val modules = ModuleManager.getAllModules()
            for (module in modules) {
                if (module.enabled) {
                    try { module.onClientTick(mc) } catch (e: Exception) {
                        com.gloam.utils.Logger.error("[Gloam] Tick error in ${module.name}", e)
                    }
                }
            }
        }

        com.gloam.utils.Logger.info("[Gloam] Registered ${MODULES.size} modules")
    }

    fun msg(text: String) {
        val mc = Minecraft.getInstance()
        mc.player?.sendMessage(net.minecraft.network.chat.Component.literal("$PREFIX $text"))
    }

    companion object {
        @JvmStatic
        fun get(): GloamClient = GloamClient
    }
}
