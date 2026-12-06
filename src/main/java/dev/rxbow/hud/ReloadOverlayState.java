package dev.rxbow.hud;

import net.minecraft.client.gui.DrawContext;

public interface ReloadOverlayState {
   boolean rxbowhud$shouldHideReloadScreen();

   void rxbowhud$renderReloadProgress(DrawContext context);
}
