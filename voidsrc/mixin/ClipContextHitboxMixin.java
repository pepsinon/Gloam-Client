package com.engineerclient.mixin;

import com.adm.features.impl.dungeon.ButtonHitboxes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Buttons and levers are tiny targets. When the module is on, the block pick tests a chest-sized box for them instead.
// Only ClipContext's shape is replaced, so the selection outline stays the block's own.
@Mixin(ClipContext.class)
public class ClipContextHitboxMixin {

    @Inject(method = "getBlockShape", at = @At("RETURN"), cancellable = true)
    private void ec$buttonHitbox(BlockState state, BlockGetter level, BlockPos pos, CallbackInfoReturnable<VoxelShape> cir) {
        // Almost every block along the ray is neither: keep the module lookup off the common path.
        if (!(state.getBlock() instanceof ButtonBlock) && !(state.getBlock() instanceof LeverBlock)) {
            return;
        }
        VoxelShape shape = ButtonHitboxes.shapeFor(state);
        if (shape != null) {
            cir.setReturnValue(shape);
        }
    }
}
