# 67 Client

67 Client is a Fabric client-side HUD and utility mod for Minecraft 1.21.11. Its original dark-and-teal settings screen is opened with **Right Shift**. Module choices are saved in `config/67-client.properties`.

## Included modules

Keystrokes, CPS, combo, reach, armor and durability status, potion-effect count, arrows, blocks, custom crosshair, hitbox shortcut hint, toggle sprint, zoom, a freelook state indicator, fullbright, coordinates, FPS, ping, clock, direction, target HUD, speed, biome, session time, compass, and memory use.

**C** activates Zoom while held; **V** toggles the Freelook indicator. The hitbox module displays the vanilla **F3+B** shortcut; it does not replace vanilla hitbox rendering. Fullbright, Toggle Sprint, HUD overlays, and Zoom can be enabled from the settings screen. The mod is client-only and does not add combat automation.

## Build

Run `./gradlew build` with Java 21 or newer. GitHub Actions builds the remapped Fabric jar on every push and pull request, then uploads it as the `67-client-<commit>` workflow artifact. Install the jar from `build/libs/` into the Minecraft `mods` folder alongside Fabric API.
