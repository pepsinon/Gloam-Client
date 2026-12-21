package com.adm.features.impl.dungeon

import com.adm.features.Module
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.ButtonBlock
import net.minecraft.world.level.block.LeverBlock
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.shapes.VoxelShape

object ButtonHitboxes : Module(
    name = "Button Hitboxes",
    key = null,
    description = "§cBan risk. §rButtons and levers get the click box of a chest."
) {
    // Exactly ChestBlock's shape: 14 wide and deep, 14 high, anchored at the block's bottom.
    private val CHEST: VoxelShape = Block.box(1.0, 0.0, 1.0, 15.0, 14.0, 15.0)

    // The shape the block pick should test, or null to keep vanilla's. Only the client-side ray reads this: the outline
    // still uses the block's own (small) shape.
    @JvmStatic
    fun shapeFor(state: BlockState): VoxelShape? {
        if (!enabled) return null
        val block = state.block
        if (block !is ButtonBlock && block !is LeverBlock) return null
        return CHEST
    }
}
