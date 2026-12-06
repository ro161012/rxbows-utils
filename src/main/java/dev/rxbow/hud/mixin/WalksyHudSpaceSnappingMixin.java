package dev.rxbow.hud.mixin;

import main.walksy.lib.core.hud.HudSpace;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({HudSpace.class})
public abstract class WalksyHudSpaceSnappingMixin {
   @Redirect(
      method = {"setScreenPosition(FF)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lmain/walksy/lib/core/hud/HudSpace;snapToAnchor(F)F",
         remap = false
      )},
      remap = false,
      require = 2
   )
   private static float rxbowhud$noSnapMagnet(float offset) {
      return offset;
   }
}
