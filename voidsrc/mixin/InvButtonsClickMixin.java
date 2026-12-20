package com.engineerclient.mixin;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Inventory Buttons: a click on one of the buttons sends its command and is swallowed
// before the container handles it. Mixin path is used because screen events missed it.
@Mixin(AbstractContainerScreen.class)
public class InvButtonsClickMixin {
    @Inject(method = "mouseClicked(Lnet/minecraft/client/input/MouseButtonEvent;Z)Z", at = @At("HEAD"), cancellable = true)
    private void gloam$invButtons(MouseButtonEvent event, boolean doubled, CallbackInfoReturnable<Boolean> cir) {
        if (com.engineerclient.misc.InvButtons.onClick((AbstractContainerScreen<?>) (Object) this, event.x(), event.y(), event.button())) {
            cir.setReturnValue(true);
        }
    }
}
