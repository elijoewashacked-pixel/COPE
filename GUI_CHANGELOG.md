# Apex Client 0.3.1-alpha — GUI update

## Visual changes

- Replaced the vanilla rectangular button screen with a custom visual-client-style panel.
- Rounded panel, cards, status badges and toggle controls are drawn with vanilla `GuiGraphics` fills.
- Accent hue cycles smoothly over time.
- Hover states interpolate instead of switching abruptly; the accent shifts while a control is hovered.
- Clicks produce a short press animation and brighten the active accent.
- Toggle controls display a pill switch and distinct ON/OFF states.
- Added local-session lock status and a custom close control.
- Kept the existing gameplay toggle actions and synthetic APEX AC test commands.

## Implementation / safety notes

- UI is custom-rendered; no external UI framework was added.
- No network, file, process-launch, or credential-handling code was added.
- Version 0.3.2-alpha removes the localhost-only check; module controls require an active server connection.
- The GUI is not an in-game screenshot or a verified runtime capture; confirm the final appearance in Minecraft after building the JAR.
