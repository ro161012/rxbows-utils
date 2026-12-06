package dev.rxbow.hud.mixin;

import dev.rxbow.hud.RxbHudMenu;
import main.walksy.lib.api.config.option.Option;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "main.walksy.lib.core.gui.widget.options.OptionRowWidget")
public abstract class WalkyLibOptionRowMixin {
   @Shadow
   @Final
   protected Option<?> option;

   @Inject(method = "resettable", at = @At("RETURN"), cancellable = true)
   private void rxbowhud$showResetForOwnOptions(boolean available, CallbackInfoReturnable<Boolean> cir) {
      if (available && !cir.getReturnValueZ() && this.option != null && this.option.canReset() && RxbHudMenu.isOwnOption(this.option)) {
         cir.setReturnValue(true);
      }
   }
}
