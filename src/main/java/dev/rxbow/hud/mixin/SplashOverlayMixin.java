package dev.rxbow.hud.mixin;

import dev.rxbow.hud.RxbHud;
import dev.rxbow.hud.ReloadOverlayState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Overlay;
import net.minecraft.client.gui.screen.SplashOverlay;
import net.minecraft.resource.ResourceReload;
import net.minecraft.util.Util;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({SplashOverlay.class})
public abstract class SplashOverlayMixin extends Overlay implements ReloadOverlayState {
   @Shadow
   @Final
   private MinecraftClient client;
   @Shadow
   @Final
   private boolean reloading;
   @Shadow
   @Final
   private ResourceReload reload;
   @Shadow
   private float progress;
   @Shadow
   private long reloadStartTime;
   @Shadow
   private long reloadCompleteTime;

   @Override
   public boolean rxbowhud$shouldHideReloadScreen() {
      return this.reloading && RxbHud.INSTANCE.config().hideReloadScreen;
   }

   @Inject(
      method = {"render"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void rxbowhud$hideReloadScreen(DrawContext context, int mouseX, int mouseY, float deltaTicks, CallbackInfo ci) {
      if (this.rxbowhud$shouldHideReloadScreen()) {
         if (this.reloadStartTime == -1L) {
            this.reloadStartTime = Util.getMeasuringTimeMs();
         }

         ci.cancel();
      }
   }

   @Override
   public void rxbowhud$renderReloadProgress(DrawContext context) {
      if (!this.rxbowhud$shouldHideReloadScreen()) {
         return;
      }

      if (this.reloadStartTime == -1L) {
         this.reloadStartTime = Util.getMeasuringTimeMs();
      }

      this.progress = MathHelper.clamp(this.progress * 0.95F + this.reload.getProgress() * 0.050000012F, 0.0F, 1.0F);
      context.createNewRootLayer();
      int width = context.getScaledWindowWidth();
      int height = context.getScaledWindowHeight();
      int halfWidth = (int)(Math.min(width * 0.75, height) * 0.5);
      int y = (int)(height * 0.8325);
      this.rxbowhud$drawProgressBar(context, width / 2 - halfWidth, y - 5, width / 2 + halfWidth, y + 5);
   }

   @Unique
   private void rxbowhud$drawProgressBar(DrawContext context, int minX, int minY, int maxX, int maxY) {
      int filledWidth = MathHelper.ceil((maxX - minX - 2) * this.progress);
      int color = 0xFFFFFFFF;
      context.fill(minX + 2, minY + 2, minX + filledWidth, maxY - 2, color);
      context.fill(minX + 1, minY, maxX - 1, minY + 1, color);
      context.fill(minX + 1, maxY, maxX - 1, maxY - 1, color);
      context.fill(minX, minY, minX + 1, maxY, color);
      context.fill(maxX, minY, maxX - 1, maxY, color);
   }

   @Inject(
      method = {"pausesGame"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void rxbowhud$keepWorldRunning(CallbackInfoReturnable<Boolean> cir) {
      if (this.rxbowhud$shouldHideReloadScreen()) {
         cir.setReturnValue(false);
      }
   }

   @Inject(
      method = {"tick"},
      at = {@At("HEAD")}
   )
   private void rxbowhud$startHiddenReload(CallbackInfo ci) {
      if (this.rxbowhud$shouldHideReloadScreen() && this.reloadStartTime == -1L) {
         this.reloadStartTime = Util.getMeasuringTimeMs();
      }
   }

   @Inject(
      method = {"tick"},
      at = {@At("TAIL")}
   )
   private void rxbowhud$finishHiddenReload(CallbackInfo ci) {
      if (this.rxbowhud$shouldHideReloadScreen()
         && this.reloadCompleteTime != -1L) {
         this.client.setOverlay(null);
      }
   }
}
