package dev.rxbow.hud.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.rxbow.hud.RxbHud;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.render.state.GuiRenderState;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({Screen.class})
public abstract class ScreenMixin {
   @Shadow
   protected abstract void applyBlur(DrawContext context);

   @Shadow
   protected abstract void renderDarkening(DrawContext context);

   @WrapOperation(
      method = {"renderBackground"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/screen/Screen;renderInGameBackground(Lnet/minecraft/client/gui/DrawContext;)V"
      )}
   )
   private void rxbowhud$blurInventoryBackground(Screen screen, DrawContext context, Operation<Void> original) {
      if (!RxbHud.INSTANCE.config().inventoryBlur || !((Object)this instanceof HandledScreen)) {
         original.call(screen, context);
      } else {
         GuiRenderState state = context.state;
         if (((GuiRenderStateAccessor)state).rxbowhud$getBlurLayer() == Integer.MAX_VALUE) {
            this.applyBlur(context);
            this.renderDarkening(context);
         }
      }
   }
}
