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
            if (!json.contains("\"keepSprintToggleOnRespawn\"")) {
               read.keepSprintToggleOnRespawn = true;
            }

            return read;
         }
      } catch (RuntimeException | IOException var2) {
         RxbHudClient.LOGGER.warn("Could not read rxbowhud.json; using default settings.", var2);
      }

      return defaults();
   }

   public synchronized void save() throws IOException {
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
}
