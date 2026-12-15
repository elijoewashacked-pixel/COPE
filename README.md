# Apex Client 0.4.0-alpha

A Fabric client mod for Minecraft Java Edition 1.21.11, targeting Java 21.

## Modules included

### Movement
- **Fly** — local no-gravity movement with jump/shift vertical control.
- **Speed** — adds horizontal movement acceleration.
- **High Jump** — increases the local jump impulse.
- **Spider** — adds an upward impulse while pressing into a wall.
- **NoFall** — resets the local fall-distance value. This does not guarantee the server will suppress fall damage.
- **BoatFly** — applies local no-gravity and directional movement to a ridden boat. Server-authoritative movement may correct it.

### Combat
- **Reach** — raises the client-side entity-interaction range attribute to 6 blocks. The server retains its own range validation and can reject out-of-range attacks.
- **TriggerBot** — automatically attacks a living entity currently under the crosshair, using normal client interaction calls.

### Visuals
- **ESP** — applies local glowing outlines to entities currently tracked by the client. It cannot reveal entities that have not been sent to the client.

### Player
- **AutoSprint** — enables sprint while forward/backward movement is held.

## Controls and interface

- **Right Shift** opens/closes the Apex Client menu.
- The interface has Movement, Combat, Visuals, and Player tabs.
- Module toggles have animated hover, click, and active-state feedback.
- A compact animated HUD lists enabled modules.

## Build

Requirements: Java 21 and Gradle. The GitHub Actions workflow builds the mod and uploads `apex-0.4.0-alpha.jar` as an artifact.

Local build command:

```bash
gradle --no-daemon clean build
```

The output JAR is under `build/libs/`.

## Important limitations

This is a client modification, not an anti-cheat bypass. Minecraft servers remain authoritative for movement, combat range, and entity interactions. Fly, Speed, BoatFly, and Reach can be corrected or rejected by a server. Module behavior can vary across server implementations and configurations.

This release has not been compiled or runtime-tested in this environment. Build it through the included GitHub Actions workflow before installing it.

## Security notes

The project source does not implement custom HTTP/TCP clients, hidden process launching, credential collection, or background downloaders. It uses the normal Fabric/Minecraft client APIs. This is a source review, not a guarantee that any compiled artifact is malware-free. Review dependencies and scan downloaded artifacts before installation.

See [MODULES.md](MODULES.md) for the exact implemented-module list and what remains unimplemented.
