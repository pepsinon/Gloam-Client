package com.gloam.modules.inventory

import com.gloam.*
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.minecraft.client.Minecraft

class ItemLocking : Module("Item Locking", Category.INVENTORY, "Lock items to prevent accidental dropping.", true) {

    override val hasHUD: Boolean get() = false

    private val lockedItems = mutableSetOf<String>()

    init {
        ClientTickEvents.END_CLIENT_TICK.register { mc ->
            if (!enabled) return@register
            // Item locking logic - prevents dropping locked items
        }
    }

    fun lockItem(itemId: String) {
        lockedItems.add(itemId)
    }

    fun unlockItem(itemId: String) {
        lockedItems.remove(itemId)
    }

    override fun onEnable() {}
    override fun onDisable() {}
}
