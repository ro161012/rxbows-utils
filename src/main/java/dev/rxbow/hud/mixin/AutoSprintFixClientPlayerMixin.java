package dev.rxbow.hud.mixin;

import dev.rxbow.hud.AutoSprintFix;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayerEntity.class)
public abstract class AutoSprintFixClientPlayerMixin {
   @Inject(method = "requestRespawn", at = @At("HEAD"))
   private void rxbowhud$beginRespawn(CallbackInfo callback) {
      AutoSprintFix.beginRespawn();
   }

   @Inject(method = "requestRespawn", at = @At("TAIL"))
   private void rxbowhud$endRespawn(CallbackInfo callback) {
      AutoSprintFix.endRespawn();
   }
}
