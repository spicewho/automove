# AutoMove (Minecraft 1.8.9 Forge)

Experimental client-side bounded movement controller using legacy OneConfig.

## Features

- Square boundary centered on the block occupied when movement starts (radius 8 = 16x16).
- OneConfig controls for radius, jumping, jump interval and interval randomness.
- Uses ordinary forward/strafing/jump key states, with no position, velocity, rotation or packet edits.
- Stops on GUI opening, disconnection, or a physical movement-key press.
- `/automove start`, `/automove stop`, `/automove center`, `/automove status`.

## Limitations

The controller does **not** generate OS mouse movement or synthetic mouse deltas. It steers with vanilla movement keys relative to your current camera orientation. Aim-assist and other combat mods are not dependencies, and interoperability is untested. Steering may stall if you aim away from the center, and a radius does not guarantee the character stays inside a platform. Use only where automation is allowed. No anticheat compatibility or bypass is claimed.

The radius is half the side length of a square, not a circular radius; radius 8 is about 16x16 blocks. A 20x20 ring should be centered with some margin. Obstacle and edge checking is conservative but not exhaustive.

## Building

Requires Java 8 for the Minecraft runtime and a Gradle-compatible JDK (Java 17 recommended for Gradle 8.5). This repository includes Gradle wrapper properties but not the binary `gradle-wrapper.jar` or launcher scripts. With local Gradle installed, run `gradle wrapper --gradle-version 8.5`, followed by `./gradlew build` (Windows: `gradlew.bat build`). The remapped mod jar will be under `build/libs/`.

Target: Minecraft 1.8.9, Forge 11.15.1.2318, legacy OneConfig 0.2.x. Recent major OneConfig releases are not interchangeable with its legacy Forge API. Compile and test in a local dev world first.
