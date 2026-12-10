package dev.rxbow.hud;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Supplier;
import main.walksy.lib.api.WalksyLibApi;
import main.walksy.lib.api.config.Config;
import main.walksy.lib.api.config.PathUtils;
import main.walksy.lib.api.config.option.Category;
import main.walksy.lib.api.config.option.Option;
import main.walksy.lib.api.config.option.OptionGroup;
import main.walksy.lib.api.config.option.Options;

public final class RxbHudMenu implements WalksyLibApi {
   public static final String NAME = "rxbow's utils";
   private static final Set<Option<?>> OWN_OPTIONS = Collections.newSetFromMap(new IdentityHashMap<>());
   private static volatile boolean dirty;
   private static volatile long dirtyAt;

   public Config define() {
      return Config.builder()
         .path(PathUtils.ofConfigDir("rxbow-hud"))
         .onSave(RxbHudMenu::apply)
         .category(tweaks())
         .build();
   }

   private static RxbHudConfig cfg() {
      return RxbHud.INSTANCE.config();
   }

   private static Category tweaks() {
      return Category.builder("Tweaks").group(generalTweaks()).build();
   }

   private static OptionGroup generalTweaks() {
      return OptionGroup.builder("Tweaks")
         .option(Options.ofKeybind("Zoom Key", RxbHudZoom.INSTANCE.zoomKey()).build())
         .option(
            bool(
               "Keep Sprint Toggle On Respawn",
               () -> cfg().keepSprintToggleOnRespawn,
               false,
               value -> cfg().keepSprintToggleOnRespawn = value
            )
         )
         .option(
            bool(
               "Remove Reloading Screen",
               () -> cfg().hideReloadScreen,
               false,
               value -> cfg().hideReloadScreen = value
            )
         )
         .option(
            bool(
               "Remove Scoreboard",
               () -> cfg().removeScoreboard,
               false,
               value -> cfg().removeScoreboard = value
            )
         )
         .option(
            bool(
               "Inventory Blur",
               () -> cfg().inventoryBlur,
               false,
               value -> cfg().inventoryBlur = value
            )
         )
         .build();
   }

   private static Option<?> bool(String name, Supplier<Boolean> getter, boolean defaultValue, Consumer<Boolean> setter) {
      return own(Options.ofBoolean(name, getter, defaultValue, value -> {
         setter.accept(value);
         markDirty();
      }).build());
   }

   public static boolean isOwnOption(Option<?> option) {
      return option != null && OWN_OPTIONS.contains(option);
   }

   private static Option<?> own(Option<?> option) {
      OWN_OPTIONS.add(option);
      return option;
   }

   public static void markDirty() {
      dirty = true;
      dirtyAt = System.currentTimeMillis();
   }

   public static void tick() {
      if (dirty && System.currentTimeMillis() - dirtyAt >= 400L) {
         dirty = false;
         apply();
      }
   }

   public static void apply() {
      RxbHud.INSTANCE.save();
   }
}
