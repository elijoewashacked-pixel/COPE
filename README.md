# Apex Client 0.3.2-alpha

A Fabric client-side mod for **Minecraft Java 1.21.11**. This release removes the previous localhost-only gate: gameplay modules are available whenever the player is connected to a multiplayer server.

**Use these modules only on servers you own or where the server owner has explicitly authorized testing.** The client does not provide stealth, anti-cheat bypass, packet spoofing, or third-party networking features.

## Requirements

- Minecraft Java Edition 1.21.11
- Fabric Loader 0.18.1 or newer
- Fabric API 0.141.1+1.21.11
- Java 21

## Open the menu

Join a server where you have permission to test and press **Right Shift**.

The menu badge shows `SERVER CONNECTED` when a world/server connection is available. Gameplay toggles are disabled while disconnected.

## Implemented gameplay modules

| Module | Behavior | Important limitation |
|---|---|---|
| Fly | Removes local client gravity; Space rises and Shift descends. | The server remains authoritative and may correct or reject movement. |
| Speed | Adds bounded horizontal acceleration while movement keys are pressed. | Server movement validation may correct excessive movement. |
| High Jump | Applies a stronger upward impulse on a fresh jump press while client-side grounded. | Server physics and collision checks remain authoritative. |
| Spider | Applies an upward impulse while the player is horizontally colliding with a wall. | Requires actual wall contact; the server may correct movement. |
| NoFall (client-side) | Clears the local client fall-distance field. | Does not disable server-side fall tracking or guarantee fall-damage prevention. |
| AutoSprint | Enables sprinting while forward/back movement is held. | Normal hunger, collision and server rules still apply. |
| AutoClicker | Sends an attack attempt every two client ticks against the entity already under the normal crosshair (nominal 10 attempts/sec at 20 TPS). | Does not extend reach, select targets, or bypass attack cooldowns. |

These are basic client-side gameplay modifiers, not a top-tier or stealth cheat suite. The server may reject movement or actions; no anti-cheat evasion logic is included.

## APEX AC synthetic detection-test buttons

The menu retains synthetic test command requests for the three checks implemented in the current APEX AC alpha:

- Reach
- AutoClicker
- Packet Sanity

These buttons send `apexac test <check>` to the current server. The server must have a compatible APEX AC build, test mode enabled, and grant the player the required permission. A client request alone cannot enable server-side test mode or override server permissions.

## Not implemented in this release

KillAura, MultiAura, AimAssist, Aimbot, TriggerBot, extended Reach, Hitbox, Criticals, AutoBlock, Blink, PingSpoof, FakeLag, Timer, NoClip, Phase, ElytraFly, vehicle manipulation, spear automation, and similar modules are not implemented. The UI does not pretend otherwise.

The APEX AC alpha also has only a small number of implemented checks. Movement modules such as Fly, Speed, HighJump and Spider require corresponding server-side checks and false-positive validation before they can be meaningfully evaluated.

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

Expected main mod output:

```text
build/libs/apex-0.3.2-alpha.jar
```

The project has not been compiled in this environment. Use GitHub Actions to compile and produce the JAR. Do not treat this source ZIP as a ready-to-run mod.
