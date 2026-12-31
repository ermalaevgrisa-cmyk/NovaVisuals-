# Nova Visuals — Minecraft 1.21.4

A starter Fabric client-side mod project with a purple ClickGUI.

## Included
- Open menu with **Right Shift**
- Search field
- Categories: All, Combat, Visuals, HUD
- Clickable module toggles
- Scrollable module list
- Config saved to `.minecraft/config/nova-visuals.json`
- Minimal Nova FPS HUD overlay

## Build
Requirements: Java 21 and Gradle 8.10+.

From this folder run:
```bash
gradle build
```
The mod jar will be in `build/libs/`.

## Install
1. Install Fabric Loader for Minecraft 1.21.4.
2. Install Fabric API for 1.21.4.
3. Copy `nova-visuals-1.0.0.jar` from `build/libs/` into `.minecraft/mods/`.

## Important implementation note
This is the first functional ClickGUI/config foundation. The toggles for Hit Particles, Target HUD, Trails, Jump Circles, Keystrokes, Armor HUD and Totem Counter currently store settings and appear in the interface; their actual rendering/gameplay hooks still need to be implemented. The HUD toggle and FPS overlay are wired.
