/*
 * Portions Copyright (c) 2019-2026 Wurst-Imperium and contributors.
 * Derived from WI Zoom (https://github.com/Wurst-Imperium/WI-Zoom),
 * licensed under GPL-3.0. See licenses/wi-zoom-GPLv3.txt.
 */
package dev.rxbow.hud.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.rxbow.hud.RxbHudZoom;
import net.minecraft.client.Mouse;
import net.minecraft.entity.player.PlayerInventory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Mouse.class})
public abstract class MouseMixin {
   @Inject(
      method = {"onMouseScroll(JDD)V"},
      at = {@At("RETURN")}
   )
   private void rxbowhud$adjustZoom(long window, double horizontal, double vertical, CallbackInfo ci) {
      RxbHudZoom.INSTANCE.onMouseScroll(vertical);
   }

   @WrapOperation(
      method = {"onMouseScroll(JDD)V"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/entity/player/PlayerInventory;setSelectedSlot(I)V"
      )
   )
   private void rxbowhud$keepHotbarWhileZooming(PlayerInventory inventory, int selectedSlot, Operation<Void> original) {
      if (!RxbHudZoom.INSTANCE.isZoomHeld()) {
         original.call(inventory, selectedSlot);
      }
   }
}
