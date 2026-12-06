package dev.rxbow.hud;

import main.walksy.lib.api.hud.HudElement;
import main.walksy.lib.core.WalksyLib;
import main.walksy.lib.core.hud.HudSpace;
import main.walksy.lib.core.hud.HudSpaces;
import main.walksy.lib.core.render.WLGraphics2D;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;

public final class RxbHudElements {
   private static final String SPRINT_ID = "rxbowhud:sprint";
   private static final String SPRINT_NAME = "Sprint Indicator";
   private static HudSpace sprint;
   private static boolean registered;
   private static boolean failureLogged;
   private static boolean syncWarned;
   private static final int SYNC_INTERVAL_TICKS = 4;
   private static int syncCounter;
   private static long nextRegisterAttemptNanos = Long.MIN_VALUE;
   private static long nextSyncAttemptNanos = Long.MIN_VALUE;

   private RxbHudElements() {
   }

   private static synchronized void register() {
      if (registered || System.nanoTime() < nextRegisterAttemptNanos) {
         return;
      }

      MinecraftClient minecraft = MinecraftClient.getInstance();
      if (minecraft != null && minecraft.getWindow() != null) {
         try {
            registerSpaces(minecraft);
         } catch (Throwable var2) {
            nextRegisterAttemptNanos = System.nanoTime() + 5_000_000_000L;
            if (!failureLogged) {
               failureLogged = true;
               RxbHudClient.LOGGER.warn("Could not register the HUD with WalksyLib's Edit HUD; will retry.", var2);
            }
         }
      }
   }

   private static void registerSpaces(MinecraftClient minecraft) {
      int screenWidth = Math.max(1, minecraft.getWindow().getScaledWidth());
      int screenHeight = Math.max(1, minecraft.getWindow().getScaledHeight());
      HudSpaces spaces = WalksyLib.getInstance().getHudSpaces();
      RxbHudConfig config = RxbHud.INSTANCE.config();
      sprint = spaces.register(SPRINT_ID, SPRINT_NAME, new RxbHudElements.SprintElement());
      snapSpace(sprint);
      if (sprint.isDefault()) {
         push(sprint, config.sprint, screenWidth, screenHeight);
      }

      registered = true;
      syncNow();
   }

   private static void push(HudSpace space, RxbHudConfig.Element element, int screenWidth, int screenHeight) {
      if (space != null && element != null) {
         space.setScale(clampScale(element.scale));
         float x = element.x * screenWidth;
         space.setScreenPosition(x, element.y * screenHeight);
      }
   }

   public static synchronized void sync() {
      if (!registered) {
         register();
      } else if (++syncCounter % SYNC_INTERVAL_TICKS == 0) {
         syncNow();
      }
   }

   private static void syncNow() {
      if (System.nanoTime() < nextSyncAttemptNanos) {
         return;
      }

      MinecraftClient minecraft = MinecraftClient.getInstance();
      if (minecraft != null) {
         int screenWidth = Math.max(1, minecraft.getWindow().getScaledWidth());
         int screenHeight = Math.max(1, minecraft.getWindow().getScaledHeight());
         RxbHudConfig config = RxbHud.INSTANCE.config();

         try {
            apply(sprint, config.sprint, screenWidth, screenHeight);
         } catch (RuntimeException var5) {
            nextSyncAttemptNanos = System.nanoTime() + 5_000_000_000L;
            if (!syncWarned) {
               syncWarned = true;
               RxbHudClient.LOGGER.warn("Could not read the WalksyLib Edit HUD layout; keeping the last position.", var5);
            }
         }
      }
   }

   public static synchronized void setSprintScale(float scale) {
      register();
      float value = clampScale(scale);
      RxbHud.INSTANCE.config().sprint.scale = value;
      if (sprint != null) {
         sprint.setScale(value);
      }

      RxbHudMenu.markDirty();
   }

   private static void apply(HudSpace space, RxbHudConfig.Element element, int screenWidth, int screenHeight) {
      if (space != null && element != null) {
         float x = space.screenX();
         x /= screenWidth;
         float y = space.screenY() / screenHeight;
         float scale = clampScale(space.scale());
         if (Math.abs(element.x - x) > 1.0E-4F || Math.abs(element.y - y) > 1.0E-4F || Math.abs(element.scale - scale) > 1.0E-4F) {
            element.x = x;
            element.y = y;
            element.scale = scale;
            element.positioned = true;
            RxbHudMenu.markDirty();
         }
      }
   }

   private static void snapSpace(HudSpace space) {
      if (space != null) {
         float snapped = RxbHudConfig.crispScale(space.scale());
         if (Math.abs(snapped - space.scale()) > 1.0E-4F) {
            space.setScale(snapped);
         }
      }
   }

   private static float clampScale(float scale) {
      return RxbHudConfig.crispScale(scale);
   }

   private static final class SprintElement implements HudElement {
      private TextRenderer cachedRenderer;
      private float cachedScale = Float.NaN;
      private String cachedText;
      private float cachedWidth = 1.0F;

      public float scaleStep() {
         return 0.1F;
      }

      public void render(WLGraphics2D graphics, float x, float y, float scale, boolean editing) {
         if (editing) {
            MinecraftClient minecraft = MinecraftClient.getInstance();
            if (minecraft != null && minecraft.textRenderer != null) {
               graphics.pose().pushMatrix();
               graphics.pose().translate(x, y);
               graphics.pose().scale(scale, scale);
               graphics.text(
                  minecraft.textRenderer,
                  RxbHud.statusText(),
                  0,
                  0,
                  RxbHud.INSTANCE.config().sprint.textColor,
                  RxbHud.INSTANCE.config().sprint.textShadow
               );
               graphics.pose().popMatrix();
            }
         }
      }

      public float width(float scale) {
         MinecraftClient minecraft = MinecraftClient.getInstance();
         if (minecraft == null || minecraft.textRenderer == null) {
            return 1.0F;
         }

         String text = RxbHud.statusText();
         TextRenderer renderer = minecraft.textRenderer;
         float factor = RxbHudElements.clampScale(scale);
         if (renderer == this.cachedRenderer && factor == this.cachedScale && text == this.cachedText) {
            return this.cachedWidth;
         }

         this.cachedRenderer = renderer;
         this.cachedScale = factor;
         this.cachedText = text;
         this.cachedWidth = renderer.getWidth(text) * factor;
         return this.cachedWidth;
      }

      public float height(float scale) {
         return 9.0F * RxbHudElements.clampScale(scale);
      }
   }
}
