# Gloam Client

# Purpose

Gloam Client is a mod meant for hypixel skyblock to provide mainly dungeon features alongside quality of life and fps features.

# Getting the jar (no release needed)

- Every push to `main` runs the **Build** workflow. Open the Actions tab, pick the latest **Build** run, and download the `GloamClient-latest` artifact (the zip contains `GloamClient-*.jar`).
- You can also run it manually: Actions → **Build** → **Run workflow**.
- With the GitHub CLI: `gh run list --workflow Build`, then `gh run download <run-id> -n GloamClient-latest`.
- Locally: `.\gradlew build` → `build\libs\GloamClient-*.jar`.

Releases are only for versioned public downloads; the artifact is the quickest way to get a dev build.

# Bundled third-party mods

Gloam bundles **Catharsis** (MIT) for SkyBlock resource packs and **SkyBlockPv** (SkyBlockPv License v1.1 / MIT with attribution) as the modern `/pv` profile viewer. Portions of this code are from the SkyBlockPv mod: https://github.com/meowdding/skyblock-pv

# Licence
