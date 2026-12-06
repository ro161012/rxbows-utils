package dev.rxbow.hud.mixin;

import dev.rxbow.hud.RxbHud;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({InGameHud.class})
public abstract class InGameHudMixin {
   @Inject(
      method = {"render"},
      at = {@At("TAIL")}
   )
   private void rxbowhud$render(DrawContext var1, RenderTickCounter var2, CallbackInfo var3) {
      RxbHud.INSTANCE.onRender(MinecraftClient.getInstance(), var1);
   }

   @Inject(
      method = {"renderScoreboardSidebar(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void rxbowhud$removeScoreboard(DrawContext context, RenderTickCounter tickCounter, CallbackInfo callback) {
      if (RxbHud.INSTANCE.config().removeScoreboard) {
         callback.cancel();
      }
   }
}
