# Custom DoomsDay Client (Fabric 1.21.11, client-only)

## Build
1. Confirm versions in gradle.properties at https://fabricmc.net/develop (they came from a third-party listing).
2. Run via GitHub Actions (see .github/workflows/build.yml) or locally with `gradle build` (JDK 21).
3. Jar: build/libs/doomsday-client-0.1.0.jar -> mods folder (needs Fabric Loader + Fabric API, Java 21).

## Use
- RIGHT SHIFT opens the GUI. Left click toggles, right click binds a key, middle click expands settings.
- Bottom-left box filters modules; on the Configs tab it is the name for "Save as".
- Configs: .minecraft/config/doomsday/*.json.
- Self-destruct is a soft unload: modules off, callbacks inert.

## Never compiled
Check first if compile fails: Loom plugin id/version, Screen.renderBackground signature, HudRenderCallback,
AttackEntityCallback lambda types, ClientConnection.disconnect(Text), StatusEffectInstance constructor,
ClientPlayerEntity.requestRespawn, Window.getHandle.
