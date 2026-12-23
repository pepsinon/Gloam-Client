package com.engineerclient.mixin.core;

import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

// SkyBlockPV 1.10.1 animates the placeholder of an accessory that has no item yet with
// (System.currentTimeMillis().toInt() / 3500) % items.size. The Int truncation goes negative half the time, and a
// negative odd value modulo 2 is -1 -> list.get(-1) -> IndexOutOfBounds while building the accessory screen.
// Coerce the index instead; require = 0 keeps it harmless if the viewer's method changes.
@Mixin(targets = "me.owdding.skyblockpv.screens.windowed.tabs.inventory.AccessoryScreen", remap = false)
public class AccessoryScreenMixin {
   @Redirect(
      method = "toDisplay(Ltech/thatgravyboat/skyblockapi/api/data/SkyBlockRarity;Lkotlin/Pair;)Lme/owdding/lib/displays/Display;",
      at = @At(value = "INVOKE", target = "Ljava/util/List;get(I)Ljava/lang/Object;"),
      remap = false,
      require = 0
   )
   private Object ec$safeGet(List<?> list, int index) {
      if (index < 0 && !list.isEmpty()) {
         index = Math.floorMod(index, list.size());
      }
      return list.get(index);
   }
}
