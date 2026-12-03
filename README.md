# Hvnner Counter

A client-side Fabric mod for Minecraft 26.3 that counts the blocks you place with "hvnner" in their name.

## Features
- Shows the total in the top-left corner
- Press **H** to show or hide it (rebindable); counting continues while hidden
- Ignores capitals and includes anvil-renamed items
- Keeps the total between restarts, shared across worlds and servers

## Install
Needs Fabric Loader 0.19.5+ and Fabric API for 26.3. Put the mod jar in your `mods` folder.

## Build
With JDK 25 and Gradle 9.6.0, run `gradle build`. The jar appears in `build/libs/`.
GitHub Actions also builds it on every push.

## Limits
Only block placements are counted (not item frames, armor stands or boats).
A placement rejected by a server might still be counted.
