package dev.rxbow.hud;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class RxbHudClient implements ClientModInitializer {
   public static final Logger LOGGER = LoggerFactory.getLogger("rxbow's utils");

   public void onInitializeClient() {
      RxbHudZoom.init();
      Runtime.getRuntime().addShutdownHook(new Thread(RxbHud.INSTANCE::save, "rxbow's utils config save"));
      ClientTickEvents.END_CLIENT_TICK.register((EndTick)client -> RxbHudMenu.tick());
   }
}
