package dev.rxbow.hud.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.rxbow.hud.MinecraftClientOverlayAccess;
import dev.rxbow.hud.ReloadOverlayState;
import dev.rxbow.hud.RxbHud;
import dev.rxbow.hud.RxbHudZoom;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.render.state.GuiRenderState;
import net.minecraft.client.gui.screen.Overlay;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({GameRenderer.class})
public abstract class GameRendererMixin {
   @Shadow
   @Final
   GuiRenderState guiState;

   @ModifyReturnValue(
      method = {"getFov(Lnet/minecraft/client/render/Camera;FZ)F"},
      at = {@At("RETURN")}
   )
   private float rxbowhud$zoomFov(float original) {
      return RxbHudZoom.INSTANCE.changeFovBasedOnZoom(original);
   }

   @Inject(
      method = {"render"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/render/GuiRenderer;render(Lcom/mojang/blaze3d/buffers/GpuBufferSlice;)V",
         shift = At.Shift.BEFORE
      )
   )
   private void rxbowhud$renderHiddenReloadProgress(CallbackInfo ci) {
      if (!RxbHud.INSTANCE.config().hideReloadScreen) {
         return;
      }

      MinecraftClient client = MinecraftClient.getInstance();
      Overlay overlay = ((MinecraftClientOverlayAccess)client).rxbowhud$getOverlay();
      if (overlay instanceof ReloadOverlayState state) {
         DrawContext context = new DrawContext(client, this.guiState, client.getWindow().getScaledWidth(), client.getWindow().getScaledHeight());
         state.rxbowhud$renderReloadProgress(context);
      }
   }
}
