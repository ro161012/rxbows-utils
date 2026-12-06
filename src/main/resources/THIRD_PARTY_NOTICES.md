# Third-party notices

This project patches the shipped **rxbow's utils** JAR (`rxbowhud`, Minecraft 1.21.11, MIT, author
rxbow). The upstream code and its licence are untouched; this file covers what the patch adds.

- **WI Zoom** — https://github.com/Wurst-Imperium/WI-Zoom, by Wurst-Imperium and contributors,
  licensed **GPL-3.0** (full text in `licenses/wi-zoom-GPLv3.txt`). The `dev.rxbow.hud.RxbHudZoom`
  zoom state, FOV calculation, mouse-sensitivity scaling and wheel adjustment, plus the
  `dev.rxbow.hud.mixin.MouseMixin` scroll handling, are a port of its **1.21.11** branch: hold the
  **V** key (rebindable in Tweaks → Zoom Key) for a 3x zoom, scroll while holding to reach up to 50x,
  and the mouse wheel does not change the selected hotbar slot while zooming.
- **No Resource Pack Warnings** — https://github.com/SpaceWalkerRS/no-resource-pack-warnings, by
  Space Walker, licensed **MIT** (full text in `licenses/no-resource-pack-warnings-MIT.txt`). The
  `dev.rxbow.hud.mixin.NoResourcePackWarningsOptionsMixin` and
  `dev.rxbow.hud.mixin.NoResourcePackWarningsPackEntryMixin` hooks are a port of its **1.21.11**
  behaviour: outdated resource and data packs no longer get a red border or an "incompatible" label,
  stay enabled across reloads, and can be applied without the confirmation screen.
- **Scoreboard Tweaks** — https://codeberg.org/MicrocontrollersDev/ScoreboardTweaks, by
  Microcontrollers, licensed **LGPL-3.0-only** (full text in
  `licenses/scoreboardtweaks-LGPLv3.txt`). Only its **Remove Scoreboard** feature is ported, via the
  `dev.rxbow.hud.mixin.InGameHudMixin` cancellation of the scoreboard-sidebar render; none of its
  scaling, colour, score-removal, positioning or debug-HUD options are included.
- **Inventory Blur** — https://github.com/Enchanted-Games/inventory-blur, by ioblackshaw
  (Enchanted_Games), licensed **CC BY-NC 4.0**. The `dev.rxbow.hud.mixin.ScreenMixin` background
  hook and the `dev.rxbow.hud.mixin.GuiRenderStateAccessor` accessor reproduce its behaviour on
  **1.21.11**: inventories opened in a world use the same blurred, darkened background as other
  menus instead of the flat in-game gradient, and only blur once per frame. No upstream code or
  texture is bundled — the vanilla in-world menu overlay is reused.
- **AutoSprintFix** — https://github.com/Fesaa/AutoSprintFix, by Amelia, licensed **LGPL-3.0**
  (upstream licence file in `licenses/autosprintfix-LICENSE.txt`). The
  `dev.rxbow.hud.AutoSprintFix` respawn guard and the two AutoSprintFix mixins are a port of its
  **1.21.11** implementation: they keep the sprint toggle enabled through
  `ClientPlayerEntity.requestRespawn()` by suppressing the `StickyKeyBinding.untoggle()` reset during
  that call (MC-263293). Exposed as **Keep Sprint Toggle On Respawn** in Sprint.
- Because those parts are derived from GPL-3.0 code, **the files added by this patch — and any jar that
  combines them with the upstream mod — are subject to the GPL-3.0 when distributed.** This build is
  for personal use: do not redistribute it without honouring that licence, and keep this file and
  `licenses/` with the jar if you do.
- WalksyLib (the config menu and Edit HUD this mod uses) and Mod Menu are separate mods and are not
  bundled here. Minecraft and Fabric API are not bundled either.
