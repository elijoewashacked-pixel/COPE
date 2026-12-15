# Apex Client — Security Review Notes

## Intended operation

Apex Client is a transparent Fabric client mod for private localhost testing. It has a loopback-address guard around every gameplay module and sends gameplay actions only through Minecraft's already-open connection.

## Source review checklist

- [x] No `java.net.Socket`, `ServerSocket`, `HttpClient`, or custom URL connection in client sources.
- [x] No `ProcessBuilder`, `Runtime.exec`, shell, or child-process creation.
- [x] No browser-profile, credential-store, Discord-token, or launcher-account access.
- [x] No obfuscated runtime string reconstruction.
- [x] No hidden download/update mechanism.
- [x] Gameplay modules are disabled for non-loopback multiplayer addresses.
- [x] Synthetic APEX AC test commands are separate from gameplay modifiers.

## Limitations

This is static source inspection only. It does not prove that dependencies, the build chain, or a future compiled artifact are free of vulnerabilities. Scan the resulting JAR and keep the test environment isolated.
