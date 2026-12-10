package dev.rxbow.hud;

public final class RxbHud {
   public static final RxbHud INSTANCE = new RxbHud();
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
}
