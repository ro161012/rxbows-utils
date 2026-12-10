package dev.rxbow.hud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.StickyKeyBinding;

/**
 * Keeps Minecraft's sprint toggle from being cleared during a respawn.
 *
 * <p>Vanilla calls {@code StickyKeyBinding.untoggle()} while
 * {@code ClientPlayerEntity.requestRespawn()} runs, which disables the sprint toggle even though
 * the player did not release the key (MC-263293). The mixins set this guard around the respawn
 * call and suppress the reset while it is active.</p>
 */
public final class AutoSprintFix {
   private static boolean respawning;

   private AutoSprintFix() {
   }

   public static void beginRespawn() {
      respawning = true;
   }

   public static void endRespawn() {
      respawning = false;
   }

   public static boolean shouldKeepSprintToggle(StickyKeyBinding binding) {
      MinecraftClient client = MinecraftClient.getInstance();
      return respawning
         && RxbHud.INSTANCE.config().keepSprintToggleOnRespawn
         && client != null
         && client.options != null
         && binding == client.options.sprintKey;
   }
}
