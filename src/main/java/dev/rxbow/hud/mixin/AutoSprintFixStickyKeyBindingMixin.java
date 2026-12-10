package dev.rxbow.hud.mixin;

import dev.rxbow.hud.AutoSprintFix;
import net.minecraft.client.option.StickyKeyBinding;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(StickyKeyBinding.class)
public abstract class AutoSprintFixStickyKeyBindingMixin {
   @Inject(method = "untoggle", at = @At("HEAD"), cancellable = true)
   private void rxbowhud$keepSprintToggle(CallbackInfo callback) {
      if (AutoSprintFix.shouldKeepSprintToggle((StickyKeyBinding)(Object)this)) {
         callback.cancel();
      }
   }
}
