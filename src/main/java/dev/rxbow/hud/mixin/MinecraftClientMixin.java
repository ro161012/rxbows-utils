package dev.rxbow.hud.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.rxbow.hud.MinecraftClientOverlayAccess;
import dev.rxbow.hud.ReloadOverlayState;
import dev.rxbow.hud.RxbHud;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Overlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({MinecraftClient.class})
public abstract class MinecraftClientMixin implements MinecraftClientOverlayAccess {
   @Shadow
   private Overlay overlay;

   @Override
   public Overlay rxbowhud$getOverlay() {
      return this.overlay;
   }

   @WrapOperation(
      method = {"tick"},
      at = @At(
         value = "FIELD",
         target = "Lnet/minecraft/client/MinecraftClient;overlay:Lnet/minecraft/client/gui/screen/Overlay;",
         ordinal = 2
      )
   )
   private Overlay rxbowhud$allowInputDuringReload(MinecraftClient client, Operation<Overlay> original) {
      return rxbowhud$visibleOverlay(original.call(client));
   }

   @ModifyReturnValue(
      method = {"getOverlay"},
      at = @At("RETURN")
   )
   private Overlay rxbowhud$hideReloadOverlay(Overlay overlay) {
      return rxbowhud$visibleOverlay(overlay);
   }

   @Unique
   private static Overlay rxbowhud$visibleOverlay(Overlay overlay) {
      if (!RxbHud.INSTANCE.config().hideReloadScreen) {
         return overlay;
      }

      return overlay instanceof ReloadOverlayState state && state.rxbowhud$shouldHideReloadScreen() ? null : overlay;
   }
}
