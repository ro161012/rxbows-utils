/*
 * Portions Copyright (c) 2019-2026 Wurst-Imperium and contributors.
 * Derived from WI Zoom (https://github.com/Wurst-Imperium/WI-Zoom),
 * licensed under GPL-3.0. See licenses/wi-zoom-GPLv3.txt.
 */
package dev.rxbow.hud;

import main.walksy.lib.api.config.value.WLKeyMapping;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.SimpleOption;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;

public final class RxbHudZoom {
   public static final RxbHudZoom INSTANCE = new RxbHudZoom();
   private static final double DEFAULT_LEVEL = 3.0;
   private static final double MIN_LEVEL = 1.0;
   private static final double MAX_LEVEL = 50.0;
   private final WLKeyMapping zoomKey = WLKeyMapping.create("key.rxbowhud.zoom", GLFW.GLFW_KEY_UNKNOWN, "rxbow's utils");
   private double currentLevel = DEFAULT_LEVEL;
   private Double defaultMouseSensitivity;

   private RxbHudZoom() {
   }

   public static void init() {
      // Calling this method initializes this class, which registers the zoom key mapping.
   }

   public WLKeyMapping zoomKey() {
      return this.zoomKey;
   }

   public boolean isZoomHeld() {
      return this.zoomKey.isDown();
   }

   public float changeFovBasedOnZoom(float fov) {
      if (!this.isZoomHeld()) {
         if (this.currentLevel != DEFAULT_LEVEL) {
            this.currentLevel = DEFAULT_LEVEL;
         }

         if (this.defaultMouseSensitivity != null) {
            MinecraftClient.getInstance().options.getMouseSensitivity().setValue(this.defaultMouseSensitivity);
            this.defaultMouseSensitivity = null;
         }

         return fov;
      }

      SimpleOption<Double> mouseSensitivity = MinecraftClient.getInstance().options.getMouseSensitivity();
      if (this.defaultMouseSensitivity == null) {
         this.defaultMouseSensitivity = mouseSensitivity.getValue();
      }

      double sensitivity = this.defaultMouseSensitivity * (1.0 / this.currentLevel);
      if (Double.compare(mouseSensitivity.getValue(), sensitivity) != 0) {
         mouseSensitivity.setValue(sensitivity);
      }

      return (float)(fov / this.currentLevel);
   }

   public void onMouseScroll(double amount) {
      if (!this.isZoomHeld()) {
         return;
      }

      if (amount > 0.0) {
         this.currentLevel *= 1.1;
      } else if (amount < 0.0) {
         this.currentLevel *= 0.9;
      }

      this.currentLevel = MathHelper.clamp(this.currentLevel, MIN_LEVEL, MAX_LEVEL);
   }
}
