# Apex Client 0.3.1-alpha — Build fix

## Fixed compilation issue

Minecraft 1.21.11's mapped Screen/ContainerEventHandler callback uses:

```java
public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick)
```

The previous source used the legacy `(double mouseX, double mouseY, int button)` signature. That caused the reported `@Override` and `super.mouseClicked(...)` compiler errors.

The handler now reads `event.button()`, `event.x()`, and `event.y()`, and delegates with `super.mouseClicked(event, doubleClick)`. The API signature is documented in the Minecraft 1.21.11 mappings and Fabric API docs.

## Not changed

The Gradle deprecation warning is separate from this compile error. It is not treated as the cause of the failed build.

## Verification

The source patch and archive were inspected locally. A full Gradle/Fabric build has not been run here; use the repository's GitHub Actions workflow to verify against the actual Minecraft/Fabric dependencies.
