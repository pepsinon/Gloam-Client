# Gloam Client

A Fabric client mod project focused on Hypixel SkyBlock dungeons, practical quality of life, and client performance.

## Direction

The first release should favor features that organize information already visible to the player and settings that only affect the local client. A useful starting set is:

- **Dungeon session summary:** track the current run's elapsed time and show a small end-of-run recap from ordinary in-game events.
- **Dungeon HUD controls:** let players position, scale, and hide informational overlays.
- **Quality of life:** provide configurable visual and interface options that do not automate inputs or interact with the server on the player's behalf.
- **Performance:** keep rendering work lightweight, avoid unnecessary per-frame allocations, and offer optional client-side visual reductions.

## Server safety

Hypixel's [allowed modifications guidance](https://support.hypixel.net/hc/en-us/articles/6472550754962-Hypixel-Allowed-Modifications) says it cannot guarantee that an unreviewed mod is allowed and advises against modifications that give a significant advantage. This project will avoid macros, automated actions, hidden-information overlays, and features that alter server-bound gameplay. Check the current rules before using any build on Hypixel; this project is not endorsed by Hypixel.

## Development

This repository currently targets Minecraft 26.3, Fabric Loader 0.20.1, and Java 25. Build with `./gradlew build` (Windows: `gradlew.bat build`).

Open the settings screen in game with **Right Shift**. The settings screen currently saves feature preferences in `config/gloam-client.properties`; feature behavior will be connected as each module is implemented.

## GitHub releases

After this project is published to GitHub, open **Actions → Release → Run workflow** and enter a new tag such as `v0.1.0`. GitHub Actions builds the mod jar and attaches it as `Gloam-Client-26.3.jar`, with the Minecraft, Fabric Loader, Fabric API, and Java requirements in the release notes. The tag must be new for each release.

## License

CC0 1.0 Universal; see [LICENSE](LICENSE).
