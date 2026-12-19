# What's New

- Bundled **SkyBlockPv 1.10.1** — the modern profile viewer now ships inside Gloam and owns `/pv`. The old EC-style viewer remains at `/gloampv` and `/voidpv` (and **P**).

- Added in-GUI setting profiles: Right Shift → Click GUI → Profiles (also `/gloam profile save|load|delete|list`).
- Added a Join Hypixel keybind (**J**) as a fallback for the title-screen button.
- Fixed the updater: releases now publish `update.json` and the client checks the latest release.
- Menu Font setting renamed to force Lato Bold as default; Full Map On Load marked red with a ban-risk warning; map doors to unidentified rooms are hidden.

- Profile Viewer is now easy to open: **P** keybind, **Right Shift → Skyblock → Profile Viewer → Open Viewer**, or `/gloampv [name]` (also `/voidpv`; `/pv` stays with SkyBlockPv if installed).

- Fixed the title screen "Join Hypixel" button: only one button is installed now, and it uses the current screen.
- Disabled predicted doors while Full Map On Load is on, and map doors now use the configured wither/blood/fairy/normal colors instead of white.
- Fixed a render crash from Sodium's chunk-build latch by disabling the latch automatically if Sodium's render list overflows.
- Fixed the bundled bold font path so Lato Bold actually loads.

- Full Map On Load now also reveals doors between block-identified rooms, plus room names and true room sizes before you enter.
- Theme color setting renamed to **Theme Color** so your old saved blue value no longer overrides the purple default.
- Added a bundled **Lato Bold** font; it's now the default menu font (with regular Lato and Minecraft still selectable).

- Removed the bundled Devgineer client code, entrypoint and mixins entirely.
- Click GUI theme is now purple by default.
- **Full Map On Load** now identifies rooms from real blocks in loaded chunks (WorldScan + room-core database) across all 36 grid positions, with no prediction.

- Bundled Catharsis inside Gloam Client, so SkyBlock legacy resource packs work without a separate install.
- Gloam chat messages now use a purple `[Gloam]` prefix.
- **Full Map On Load** now draws the real map data from the server (including undiscovered rooms) instead of predicted guesses.

- Fixed the Etherwarp and Leap Menu crashes: the access widener is now declared in fabric.mod.json so the game applies it.
- Added a **Menu Font** selector (Click GUI module) with a bundled free Lato font, plus Minecraft's default as an option.
- Renamed user-facing ADM / Engineer Client / EC / Void text to Gloam / GC; the command is now `/gloam` with `/gc` aliases.
- Release notes now show **What's New** at the top, above the install details.

- Fixed the startup/login crash and render crash caused by looking up the old `engineerclient` mod id; version lookups now use `gloam-client`.
- Fixed the `/adm` command alias registration crash (was looking up the old `void` root command).

- Added **Send Score To Party** toggle so 270/300 score alerts also go to party chat.
- Player Size now has an **Apply To** selector (Only You / Other Players / Everyone).
- **Slot Binds** now defaults to **L** as the binding key.

- Added a **Full Map On Load** toggle to the Dungeon Map: reveals the predicted full dungeon map immediately when you load into a dungeon, instead of waiting for the run to start.

- Replaced the mod icon with the purple crescent moon logo.
- Right Shift is now the default key for opening the Gloam Client menu.
- Removed stale 1.21.4 version text; the mod targets Minecraft 26.3.
- Turned placeholder features into working ones: secret waypoints, terracotta timer,
  boss bar, leap menu, splits, dungeon highlights, Livid solver, door/blood alerts,
  terminals and devices, melody cues, spring boots charge, TPS HUD, and auto sprint.
- Removed fake "Active" overlays from features that are not implemented yet.
