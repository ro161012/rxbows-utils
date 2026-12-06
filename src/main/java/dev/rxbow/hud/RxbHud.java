package dev.rxbow.hud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import net.minecraft.util.Language;
import net.minecraft.util.math.MathHelper;
import org.joml.Matrix3x2fStack;

public final class RxbHud {
   public static final RxbHud INSTANCE = new RxbHud();
   private static final Text STATUS_TEXT = Text.translatable("rxbowhud.status.toggled");
   private final RxbHudConfig config = RxbHudConfig.load();

   private RxbHud() {
   }

   public RxbHudConfig config() {
      return this.config;
   }

   public void save() {
      try {
         this.config.save();
      } catch (Exception var2) {
         RxbHudClient.LOGGER.warn("Could not save rxbowhud.json.", var2);
      }
   }

   private static String statusText;
   private static Language statusLanguage;
   private static TextRenderer sprintWidthRenderer;
   private static String sprintWidthText;
   private static int sprintWidth = 1;

   public static String statusText() {
      Language language = Language.getInstance();
      if (statusText == null || language != statusLanguage) {
         statusText = STATUS_TEXT.getString();
         statusLanguage = language;
      }

      return statusText;
   }

   public void onRender(MinecraftClient var1, DrawContext var2) {
      if (var1.options.hudHidden || !this.config.sprint.enabled) {
         return;
      }

      if (var1.player != null && this.shouldShowSprint(var1)) {
         drawSprint(this.config.sprint, var2, var1, statusText());
      }
   }

   private boolean shouldShowSprint(MinecraftClient var1) {
      return var1.options != null
         && var1.player != null
         && Boolean.TRUE.equals(var1.options.getSprintToggled().getValue())
         && var1.options.sprintKey.isPressed()
         && (this.config.sprintShowWhileStill || var1.player.isSprinting());
   }

   private static long anchoredPosition(RxbHudConfig.Element var0, int var1, int var2, int var3, int var4) {
      float var5 = Math.max(0.0F, (float)(var3 - var1));
      float var6 = Math.max(0.0F, (float)(var4 - var2));
      int var7;
      int var8;
      if (!var0.positioned) {
         var7 = Math.round(MathHelper.clamp(var0.x * var3, 0.0F, var5));
         var8 = Math.round(MathHelper.clamp(var0.y * var4, 0.0F, var6));
         var0.x = (float)var7 / var3;
         var0.y = (float)var8 / var4;
         var0.positioned = true;
         RxbHudMenu.markDirty();
      } else {
         var7 = Math.round(MathHelper.clamp(var0.x * var3, 0.0F, var5));
         var8 = Math.round(MathHelper.clamp(var0.y * var4, 0.0F, var6));
      }

      return (long)var7 << 32 | var8 & 4294967295L;
   }

   private static float elementScale(RxbHudConfig.Element var0) {
      return Float.isFinite(var0.scale) ? MathHelper.clamp(var0.scale, 0.5F, 4.0F) : 1.0F;
   }

   private static void drawScaledText(
      DrawContext var0, TextRenderer var1, String var2, float var3, float var4, float var5, int var6, boolean var7
   ) {
      if (var2 != null && !var2.isEmpty()) {
         if (var5 == 1.0F) {
            var0.drawText(var1, var2, Math.round(var3), Math.round(var4), var6, var7);
         } else {
            Matrix3x2fStack var10 = var0.getMatrices();
            var10.pushMatrix();

            try {
               int var11 = (int)Math.floor(var3);
               int var12 = (int)Math.floor(var4);
               float var13 = var3 - var11;
               float var14 = var4 - var12;
               var10.translate(var11, var12);
               var10.scale(var5, var5);
               var10.translate(var13 / var5, var14 / var5);
               var0.drawText(var1, var2, 0, 0, var6, var7);
            } finally {
               var10.popMatrix();
            }
         }
      }
   }

   private static void drawSprint(RxbHudConfig.Element var0, DrawContext var1, MinecraftClient var2, String var3) {
      if (var0 != null && var1 != null && var2 != null && var3 != null && !var3.isEmpty()) {
         int var5 = Math.max(1, var2.getWindow().getScaledWidth());
         int var6 = Math.max(1, var2.getWindow().getScaledHeight());
         TextRenderer var7 = var2.textRenderer;
         float var8 = elementScale(var0);
         int var9;
         if (var7 == sprintWidthRenderer && var3 == sprintWidthText) {
            var9 = sprintWidth;
         } else {
            var9 = var7.getWidth(var3);
            sprintWidthRenderer = var7;
            sprintWidthText = var3;
            sprintWidth = var9;
         }
         byte var10 = 9;
         int var11 = Math.max(1, (int)Math.ceil(var9 * var8));
         int var12 = Math.max(1, (int)Math.ceil(var10 * var8));
         long var13 = anchoredPosition(var0, var11, var12, var5, var6);
         int var15 = (int)(var13 >>> 32);
         int var16 = (int)var13;
         drawScaledText(var1, var7, var3, var15, var16, var8, var0.textColor | 0xFF000000, var0.textShadow);
      }
   }
}
