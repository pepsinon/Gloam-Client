package com.gloam.modules.inventory

import com.gloam.*
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.minecraft.client.Minecraft

class ItemBinds : Module("Item Binds", Category.INVENTORY, "Bind items to keys for quick access.", true) {

    override val hasHUD: Boolean get() = false

    private val itemBinds = mutableMapOf<Int, String>() // key code -> item id

    init {
        ClientTickEvents.END_CLIENT_TICK.register { mc ->
            if (!enabled) return@register
            // Item bind logic - equips bound item when key pressed
        }
    }

    fun bindItem(keyCode: Int, itemId: String) {
        itemBinds[keyCode] = itemId
    }

    override fun onEnable() {}
    override fun onDisable() {}
}
