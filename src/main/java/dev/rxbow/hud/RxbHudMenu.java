package dev.rxbow.hud;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import main.walksy.lib.api.WalksyLibApi;
import main.walksy.lib.api.config.Config;
import main.walksy.lib.api.config.PathUtils;
import main.walksy.lib.api.config.option.AvailabilityMode;
import main.walksy.lib.api.config.option.Category;
import main.walksy.lib.api.config.option.Option;
import main.walksy.lib.api.config.option.OptionGroup;
import main.walksy.lib.api.config.option.Options;
import main.walksy.lib.api.config.value.WLColor;

public final class RxbHudMenu implements WalksyLibApi {
   public static final String NAME = "rxbow's utils";
   private static final String HIDE_SPRINT = "Enable Show Sprint Indicator";
   private static final Supplier<Boolean> SPRINT_ON = () -> cfg().sprint.enabled;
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

   private static OptionGroup sprintGroup() {
      return OptionGroup.builder("Sprint")
         .option(
            bool(
               "Show Sprint Indicator",
               () -> RxbHud.INSTANCE.config().sprint.enabled,
               false,
               value -> RxbHud.INSTANCE.config().sprint.enabled = value
            )
         )
         .option(
            bool(
               "Show Without Moving",
               () -> RxbHud.INSTANCE.config().sprintShowWhileStill,
               true,
               value -> RxbHud.INSTANCE.config().sprintShowWhileStill = value,
               SPRINT_ON,
               HIDE_SPRINT
            )
         )
         .option(
            colour(
               "Text Colour",
               () -> RxbHud.INSTANCE.config().sprint.textColor,
               -1,
               value -> RxbHud.INSTANCE.config().sprint.textColor = value,
               SPRINT_ON,
               HIDE_SPRINT
            )
         )
         .option(
            bool(
               "Text Shadow",
               () -> RxbHud.INSTANCE.config().sprint.textShadow,
               true,
               value -> RxbHud.INSTANCE.config().sprint.textShadow = value,
               SPRINT_ON,
               HIDE_SPRINT
            )
         )
         .option(
            number(
               "Text Size",
               () -> RxbHud.INSTANCE.config().sprint.scale,
               1.0F,
               RxbHudConfig.MIN_SCALE,
               RxbHudConfig.MAX_SCALE,
               0.1F,
               RxbHudElements::setSprintScale,
               SPRINT_ON,
               HIDE_SPRINT
            )
         )
         .option(
            bool(
               "Keep Sprint Toggle On Respawn",
               () -> RxbHud.INSTANCE.config().keepSprintToggleOnRespawn,
               false,
               value -> RxbHud.INSTANCE.config().keepSprintToggleOnRespawn = value
            )
         )
         .build();
   }

   private static RxbHudConfig cfg() {
      return RxbHud.INSTANCE.config();
   }

   private static Category tweaks() {
      return Category.builder("Tweaks")
         .group(sprintGroup())
         .group(generalTweaks())
         .build();
   }

   private static OptionGroup generalTweaks() {
      return OptionGroup.builder("Tweaks")
         .option(Options.ofKeybind("Zoom Key", RxbHudZoom.INSTANCE.zoomKey()).build())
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
      return bool(name, getter, defaultValue, setter, null, null);
   }

   private static Option<?> bool(
      String name, Supplier<Boolean> getter, boolean defaultValue, Consumer<Boolean> setter, Supplier<Boolean> available, String hiddenHint
   ) {
      var builder = Options.ofBoolean(name, getter, defaultValue, value -> {
         setter.accept(value);
         markDirty();
      });
      if (available != null) {
         builder.availability(available, hiddenHint, AvailabilityMode.HIDE);
      }

      return own(builder.build());
   }

   private static Option<?> colour(
      String name, IntSupplier getter, int defaultValue, IntConsumer setter, Supplier<Boolean> available, String hiddenHint
   ) {
      var builder = Options.ofColor(name, () -> argb(getter.getAsInt()), argb(defaultValue), value -> {
         setter.accept(toArgb(value));
         markDirty();
      });
      if (available != null) {
         builder.availability(available, hiddenHint, AvailabilityMode.HIDE);
      }

      return own(builder.build());
   }

   private static Option<?> number(
      String name,
      Supplier<Float> getter,
      float defaultValue,
      float min,
      float max,
      float step,
      Consumer<Float> setter,
      Supplier<Boolean> available,
      String hiddenHint
   ) {
      var builder = Options.ofNumber(name, getter, defaultValue, value -> {
         setter.accept(value);
         markDirty();
      }).range(min, max, step);
      if (available != null) {
         builder.availability(available, hiddenHint, AvailabilityMode.HIDE);
      }

      return own(builder.build());
   }

   public static boolean isOwnOption(Option<?> option) {
      return option != null && OWN_OPTIONS.contains(option);
   }

   private static Option<?> own(Option<?> option) {
      OWN_OPTIONS.add(option);
      return option;
   }

   private static int toArgb(WLColor value) {
      return value.getAlpha() << 24 | value.getRed() << 16 | value.getGreen() << 8 | value.getBlue();
   }

   private static WLColor argb(int value) {
      return new WLColor(value >> 16 & 0xFF, value >> 8 & 0xFF, value & 0xFF, value >>> 24 == 0 ? 255 : value >>> 24);
   }

   public static void markDirty() {
      dirty = true;
      dirtyAt = System.currentTimeMillis();
   }

   public static void tick() {
      RxbHudElements.sync();
      if (dirty && System.currentTimeMillis() - dirtyAt >= 400L) {
         dirty = false;
         apply();
      }
   }

   public static void apply() {
      RxbHud.INSTANCE.save();
   }
}
