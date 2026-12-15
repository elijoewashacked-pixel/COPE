# Apex Client 0.3.1-alpha — Build Status

- Project targets remain Minecraft 1.21.11, Fabric Loader 0.18.1+, Fabric API 0.141.1+1.21.11 and Java 21.
- Updated the in-game screen with custom rounded panels, animated hue accents, interpolated hover states, ON/OFF switches and click press feedback.
- Updated the Gradle version and GitHub Actions artifact path to `apex-0.3.1-alpha.jar`.
- Changed GUI source passed a Java 21 syntax/type smoke compile against temporary API-shape stubs. This only checks Java syntax and local method consistency; it is not a compile against Minecraft/Fabric classes.
- JSON, Gradle properties, workflow path and source structure were statically checked.
- Full Gradle/Fabric compile: **not run** (Gradle is not installed in this environment).
- In-game visual test: **not run**.
- Module behavior / Paper 1.21.11 detection test: **not run**.

Use the included GitHub Actions workflow to compile the real Fabric mod. After a successful workflow, install the artifact in a separate Fabric 1.21.11 instance and inspect the menu in-game.


## 0.3.1-alpha — Minecraft 1.21.11 mouse event compatibility fix

- Updated `ApexClientScreen.mouseClicked` to the 1.21.11 `MouseButtonEvent, boolean` signature.
- Reads button and pointer coordinates from `MouseButtonEvent.button()`, `x()`, and `y()`.
- Delegates unhandled clicks using `super.mouseClicked(event, doubleClick)`.
- The Gradle deprecation notice was not the compilation failure; the previous method signature caused the three Java compiler errors.
- Full Fabric/Gradle build still needs to be run by GitHub Actions.
