package dev.rxbow.hud;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import net.fabricmc.loader.api.FabricLoader;

public final class RxbHudConfig {
   public static final float MIN_SCALE = 0.3F;
   public static final float MAX_SCALE = 8.0F;
   public RxbHudConfig.Element sprint = disabledElement(1, 1);
   public boolean sprintShowWhileStill = true;
   public boolean keepSprintToggleOnRespawn = false;
   public boolean hideReloadScreen = false;
   public boolean removeScoreboard = false;
   public boolean inventoryBlur = false;
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

   public static RxbHudConfig defaults() {
      return new RxbHudConfig();
   }

   public static RxbHudConfig load() {
      try {
         Path path = path();
         if (!Files.exists(path)) {
            return defaults();
         }

         if (!Files.isRegularFile(path)) {
            throw new IOException("rxbowhud.json is not a regular file.");
         }

         String json = Files.readString(path);
         RxbHudConfig read = (RxbHudConfig)GSON.fromJson(json, RxbHudConfig.class);
         if (read != null) {
            if (read.sprint == null) {
               read.sprint = disabledElement(1, 1);
            }

            if (!json.contains("\"keepSprintToggleOnRespawn\"")) {
               read.keepSprintToggleOnRespawn = true;
            }

            read.sanitize();
            return read;
         }
      } catch (RuntimeException | IOException var2) {
         RxbHudClient.LOGGER.warn("Could not read rxbowhud.json; using default settings.", var2);
      }

      return defaults();
   }

   public void save() throws IOException {
      this.sanitize();
      Path path = path();
      Path parent = path.getParent();
      if (parent != null) {
         try {
            Files.createDirectories(parent);
         } catch (SecurityException var9) {
            throw new IOException("Cannot create the HUD config directory.", var9);
         }
      }

      Path temporary = path.resolveSibling(path.getFileName() + ".tmp");

      try {
         Files.writeString(temporary, GSON.toJson(this), StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE);

         try {
            Files.move(temporary, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
         } catch (AtomicMoveNotSupportedException var7) {
            Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING);
         }
      } catch (IOException var8) {
         try {
            Files.deleteIfExists(temporary);
         } catch (IOException var6) {
            var8.addSuppressed(var6);
         }

         throw var8;
      }
   }

   private static Path path() {
      return FabricLoader.getInstance().getConfigDir().resolve("rxbowhud.json");
   }

   public void sanitize() {
      if (this.sprint == null) {
         this.sprint = disabledElement(1, 1);
      }

      this.sprint.sanitize();
   }

   private static RxbHudConfig.Element disabledElement(int x100, int y100) {
      RxbHudConfig.Element element = new RxbHudConfig.Element(x100, y100);
      element.enabled = false;
      return element;
   }

   public static float crispScale(float scale) {
      float value = clampFinite(scale, 1.0F, MIN_SCALE, MAX_SCALE);
      return Math.max(MIN_SCALE, Math.min(MAX_SCALE, Math.round(value * 10.0F) / 10.0F));
   }

   private static float clampFinite(float value, float fallback, float minimum, float maximum) {
      return !Float.isFinite(value) ? fallback : Math.max(minimum, Math.min(maximum, value));
   }

   public static final class Element {
      public boolean enabled = true;
      public float x;
      public float y;
      public float scale = 1.0F;
      public int textColor = -1;
      public boolean textShadow = true;
      public boolean positioned = false;

      public Element() {
      }

      public Element(int x100, int y100) {
         this.x = x100 / 100.0F;
         this.y = y100 / 100.0F;
      }

      public void sanitize() {
         this.x = RxbHudConfig.clampFinite(this.x, 0.0F, 0.0F, 1.0F);
         this.y = RxbHudConfig.clampFinite(this.y, 0.5F, 0.0F, 1.0F);
         this.scale = RxbHudConfig.crispScale(this.scale);
         if ((this.textColor & 0xFF000000) == 0) {
            this.textColor |= -16777216;
         }
      }
   }
}
