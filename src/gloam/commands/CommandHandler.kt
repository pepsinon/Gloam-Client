package com.gloam.commands

import com.gloam.ClickGUI
import com.gloam.GloamClient
import com.gloam.Logger
import com.gloam.ModuleManager
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager
import net.minecraft.text.Text

object CommandHandler {

    fun register() {
        ClientCommandRegistrationCallback.EVENT.register { dispatcher, registry ->
            dispatcher.register(ClientCommandManager.literal("gloam").executes { context ->
                ClickGUI.open()
                val player = context.source.player
                if (player != null) {
                    player.sendMessage(Text.literal("§8[§7Gloam§8] GUI opened (Right Shift)"), false)
                }
                1
            })

            dispatcher.register(ClientCommandManager.literal("gloam").then(
                ClientCommandManager.literal("modules")
            ).executes { context ->
                val player = context.source.player
                if (player != null) {
                    player.sendMessage(Text.literal("§8[§7Gloam§8] Modules:"), false)
                    for (module in ModuleManager.getAllModules()) {
                        val state = if (module.enabled) "§aON" else "§cOFF"
                        player.sendMessage(Text.literal("  §7${module.name}: $state"), false)
                    }
                }
                1
            })

            dispatcher.register(ClientCommandManager.literal("gloam").then(
                ClientCommandManager.literal("help")
            ).executes { context ->
                val player = context.source.player
                if (player != null) {
                    player.sendMessage(Text.literal("§8[§7Gloam§8] Commands:"), false)
                    player.sendMessage(Text.literal("  /gloam - Open settings GUI"), false)
                    player.sendMessage(Text.literal("  /gloam modules - List all modules"), false)
                    player.sendMessage(Text.literal("  Right Shift - Toggle GUI"), false)
                }
                1
            })
        }
        Logger.info("Registered /gloam commands")
    }
}
