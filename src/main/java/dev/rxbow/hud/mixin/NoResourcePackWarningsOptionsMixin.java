package dev.rxbow.hud.mixin;

import net.minecraft.client.option.GameOptions;
import net.minecraft.resource.ResourcePackCompatibility;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Port of No Resource Pack Warnings by Space Walker (MIT).
 * Keeps outdated resource packs enabled instead of treating them as incompatible.
 */
@Mixin(GameOptions.class)
public abstract class NoResourcePackWarningsOptionsMixin {
   @Redirect(
      method = "refreshResourcePacks",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/resource/ResourcePackCompatibility;isCompatible()Z"
      )
   )
   private boolean rxbowhud$treatPacksAsCompatible(ResourcePackCompatibility compatibility) {
      return true;
   }

   @Redirect(
      method = "addResourcePackProfilesToManager",
      at = @At(
         value = "INVOKE",
         ordinal = 0,
         target = "Lnet/minecraft/resource/ResourcePackCompatibility;isCompatible()Z"
      )
   )
   private boolean rxbowhud$keepPacksEnabled(ResourcePackCompatibility compatibility) {
      return true;
   }
}
