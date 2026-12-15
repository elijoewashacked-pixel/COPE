# Apex Client 0.3.0-alpha

A Fabric client-side mod for **authorized testing on a private Minecraft Java 1.21.11 server running on the same computer**.

This build adds actual client gameplay modifiers. It is not a research-only document or a synthetic-only menu. The gameplay modules change the local player's client state and send the normal resulting Minecraft movement/actions through the game's existing connection.

## Requirements

- Minecraft Java Edition 1.21.11
- Fabric Loader 0.18.1 or newer
- Fabric API 0.141.1+1.21.11
- Java 21

## Visual interface (0.3.0-alpha)

The Right Shift menu now uses a custom-rendered visual-client-style interface: rounded dark panels, a slowly cycling accent hue, smooth hover interpolation, active-state switches, and short click-press feedback. All visual effects are rendered through Minecraft's normal `GuiGraphics` API. No external UI framework or network dependency was added.


## Open the menu

Join your own Paper server using `localhost`, `127.0.0.1`, or `::1`, then press **Right Shift**.

Gameplay modifiers are disabled unless the current multiplayer server address is loopback. The guard is checked every client tick; moving to a non-loopback server disables the modules. This is a safety check for the test build, not a cryptographic security boundary.

## Implemented gameplay modules

| Module | Behavior | Important limitation |
|---|---|---|
| Fly | Removes local client gravity; Space rises and Shift descends. | Paper may correct or reject the resulting movement. |
| Speed | Adds bounded horizontal acceleration while movement keys are pressed. | Server movement validation may correct excessive movement. |
| High Jump | Applies a stronger upward impulse on a fresh jump press while client-side grounded. | Server physics and collision checks remain authoritative. |
| Spider | Applies an upward impulse while the player is horizontally colliding with a wall. | Requires actual wall contact; server may correct it. |
| NoFall (client-side) | Clears the local client fall-distance field. | This does **not** disable server-side fall tracking or guarantee fall-damage prevention. |
| AutoSprint | Enables sprinting while forward/back movement is held. | Normal hunger, collision and server rules still apply. |
| AutoClicker | Sends an attack attempt every two client ticks against the entity already under the normal crosshair (nominal 10 attempts/sec at 20 TPS). | Does not extend reach, select targets, or bypass attack cooldowns. |

## APEX AC synthetic detection-test buttons

The menu also retains synthetic test commands for the three checks implemented in the current APEX AC alpha:

- Reach
- AutoClicker
- Packet Sanity

These buttons call the server's `/apexac test` command. They are separate from gameplay modules. Server-side test mode must be enabled, the player must have the test permission, and the connection must be loopback.

## Not implemented in this release

This is not a full implementation of every planned client modification. KillAura, MultiAura, AimAssist, Aimbot, TriggerBot, extended Reach, Hitbox, Criticals, AutoBlock, Blink, PingSpoof, FakeLag, Timer, NoClip, Phase, ElytraFly, vehicle manipulation, spear automation, and similar modules are not implemented in this release. The UI does not pretend otherwise.

The current APEX AC alpha also has only three registered checks. Fly, Speed, HighJump, Spider, NoFall and vehicle checks must be implemented and validated in APEX AC before these client modules can exercise corresponding detection logic.

## Security and privacy

- No custom sockets or HTTP clients.
- No external endpoints or downloads.
- No `ProcessBuilder`, shell execution, or child-process launchers.
- No browser, credential, token, or local account-file access.
- No string obfuscation or hidden payloads.
- No stealth or anti-cheat evasion features.
- Uses Minecraft's existing connection only.

This is a source-level security design statement, not a guarantee that any compiled software is risk-free. Review and scan the built JAR before installing it.

## Build

The included GitHub Actions workflow builds the client with Java 21 and Gradle 9.2.1:

```bash
gradle --no-daemon clean build
```

Expected output:

```text
build/libs/apex-0.3.0-alpha.jar
```

The source package has not been compiled in this environment because Gradle is not installed here. Use the included GitHub Actions workflow to compile and produce the JAR. Do not treat this source ZIP itself as a ready-to-run mod.
