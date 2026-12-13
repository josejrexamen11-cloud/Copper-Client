# Copper Client runtime migration

Copper's original launcher Activity was a UI prototype and did not contain a Minecraft Java runtime. The `copper-runtime.yml` workflow now builds the real Android game engine from the upstream Amethyst Android source (PojavLauncher successor), then applies Copper's app ID, display name, and icon.

## What this build includes

- The upstream Android Minecraft Java runtime, Java/JRE support, rendering/input stack, and game launch pipeline.
- Upstream Fabric, Forge, and NeoForge loader installation.
- The upstream Modrinth and CurseForge mod/modpack browser and installer, which installs compatible downloads into the runtime's selected game profile.
- CurseForge API access is optional and requires the repository Actions secret `CURSEFORGE_API_KEY`; Modrinth does not require that key.
- Copper Client application identity and Copper icon.
- The APK is built from the pinned upstream branch selected in the workflow and uploaded as a GitHub Actions artifact.

## Important current limitation

This is the runtime foundation, not yet a merged Copper UI. The APK currently uses the upstream Amethyst launcher screens with Copper branding. Copper's custom dashboard and its Modrinth/CurseForge catalog are still separate code and are not yet wired into the engine's selected Minecraft instance. Do not describe the existing catalog downloader as in-game mod support until that bridge is implemented and tested.

## License

Amethyst Android is licensed under LGPL-3.0. Its source, notices, and dependency license files are retained in the runtime checkout. See https://github.com/AngelAuraMC/Amethyst-Android and its LICENSE file. This repository's branding script makes only app identity/icon edits and does not remove upstream notices.
