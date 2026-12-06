package dev.rxbow.hud.mixin;

import net.minecraft.client.gui.screen.pack.PackListWidget;
import net.minecraft.resource.ResourcePackCompatibility;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Port of No Resource Pack Warnings by Space Walker (MIT).
 * Suppresses the red border, "incompatible" label and confirmation screen in the pack list.
 */
@Mixin(PackListWidget.ResourcePackEntry.class)
public abstract class NoResourcePackWarningsPackEntryMixin {
   @Redirect(
      method = "render",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/resource/ResourcePackCompatibility;isCompatible()Z"
      )
   )
   private boolean rxbowhud$hideIncompatibleAppearance(ResourcePackCompatibility compatibility) {
      return true;
   }

   @Redirect(
      method = "enable",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/resource/ResourcePackCompatibility;isCompatible()Z"
      )
   )
   private boolean rxbowhud$enableWithoutConfirmation(ResourcePackCompatibility compatibility) {
      return true;
   }
}
