package com.engineerclient.mixin;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Inventory Buttons at the end of the screen's own render: item tooltips are flushed after this,
// so they always draw over the buttons (z-order, not hiding).
@Mixin(AbstractContainerScreen.class)
public class InvButtonsRenderMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V", at = @At("TAIL"))
    private void gloam$invButtons(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        com.engineerclient.misc.InvButtons.onRender(graphics, (AbstractContainerScreen<?>) (Object) this, mouseX, mouseY);
    }
}
