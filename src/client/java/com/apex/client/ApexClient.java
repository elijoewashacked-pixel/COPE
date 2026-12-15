package com.apex.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;


/**
 * APEX Client provides transparent gameplay-modification modules for authorized
 * testing on servers where the operator has granted permission. It deliberately
 * does not contain stealth, anti-cheat bypass, or third-party network code.
 */
public final class ApexClient implements ClientModInitializer {
    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath("apex", "client")
    );

    private static final KeyMapping OPEN_MENU = KeyBindingHelper.registerKeyBinding(
            new KeyMapping("key.apex.open_menu", InputConstants.Type.KEYSYM,
                    GLFW.GLFW_KEY_RIGHT_SHIFT, CATEGORY)
    );

    private static boolean flyEnabled;
    private static boolean speedEnabled;
    private static boolean highJumpEnabled;
    private static boolean spiderEnabled;
    private static boolean noFallEnabled;
    private static boolean autoSprintEnabled;
    private static boolean autoClickerEnabled;
    private static int autoClickTicks;

    private static boolean jumpWasDown;
    private static boolean changedNoGravity;
    private static LocalPlayer gravityOwner;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            tickModules(client);
            while (OPEN_MENU.consumeClick()) {
                if (client.screen == null) {
                    client.setScreen(new ApexClientScreen());
                }
            }
        });
    }

    /** Modules are available whenever the player is connected to a server. */
    static boolean canToggle(Minecraft client) {
        return client.player != null && client.getConnection() != null;
    }

    static boolean isFlyEnabled() { return flyEnabled; }
    static boolean isSpeedEnabled() { return speedEnabled; }
    static boolean isHighJumpEnabled() { return highJumpEnabled; }
    static boolean isSpiderEnabled() { return spiderEnabled; }
    static boolean isNoFallEnabled() { return noFallEnabled; }
    static boolean isAutoSprintEnabled() { return autoSprintEnabled; }
    static boolean isAutoClickerEnabled() { return autoClickerEnabled; }

    static void toggleFly() { flyEnabled = !flyEnabled; }
    static void toggleSpeed() { speedEnabled = !speedEnabled; }
    static void toggleHighJump() { highJumpEnabled = !highJumpEnabled; }
    static void toggleSpider() { spiderEnabled = !spiderEnabled; }
    static void toggleNoFall() { noFallEnabled = !noFallEnabled; }
    static void toggleAutoSprint() { autoSprintEnabled = !autoSprintEnabled; }
    static void toggleAutoClicker() { autoClickerEnabled = !autoClickerEnabled; autoClickTicks = 0; }

    private static void tickModules(Minecraft client) {
        LocalPlayer player = client.player;
        if (player == null) {
            restoreGravity();
            disableAll();
            jumpWasDown = false;
            return;
        }

        if (gravityOwner != null && gravityOwner != player) {
            restoreGravity();
        }

        // Fly: remove local gravity and use jump/sneak for vertical movement.
        if (flyEnabled) {
            if (!player.isNoGravity()) {
                player.setNoGravity(true);
                changedNoGravity = true;
                gravityOwner = player;
            }
            Vec3 velocity = player.getDeltaMovement();
            double vertical = 0.0;
            if (client.options.keyJump.isDown()) vertical += 0.24;
            if (client.options.keyShift.isDown()) vertical -= 0.24;
            player.setDeltaMovement(velocity.x, vertical, velocity.z);
        } else {
            restoreGravity();
        }

        // Speed: add bounded horizontal acceleration in the pressed movement direction.
        if (speedEnabled) {
            double forward = (client.options.keyUp.isDown() ? 1.0 : 0.0)
                    - (client.options.keyDown.isDown() ? 1.0 : 0.0);
            double strafe = (client.options.keyRight.isDown() ? 1.0 : 0.0)
                    - (client.options.keyLeft.isDown() ? 1.0 : 0.0);
            double length = Math.sqrt(forward * forward + strafe * strafe);
            if (length > 0.0) {
                forward /= length;
                strafe /= length;
                double yaw = Math.toRadians(player.getYRot());
                double dirX = strafe * Math.cos(yaw) - forward * Math.sin(yaw);
                double dirZ = forward * Math.cos(yaw) + strafe * Math.sin(yaw);
                Vec3 velocity = player.getDeltaMovement();
                double vx = velocity.x + dirX * 0.055;
                double vz = velocity.z + dirZ * 0.055;
                double horizontal = Math.sqrt(vx * vx + vz * vz);
                double maxHorizontal = 0.78;
                if (horizontal > maxHorizontal) {
                    double scale = maxHorizontal / horizontal;
                    vx *= scale;
                    vz *= scale;
                }
                player.setDeltaMovement(vx, velocity.y, vz);
            }
        }

        boolean jumpDown = client.options.keyJump.isDown();
        if (highJumpEnabled && jumpDown && !jumpWasDown && player.onGround()) {
            Vec3 velocity = player.getDeltaMovement();
            player.setDeltaMovement(velocity.x, 0.86, velocity.z);
        }

        // Spider: when pressed against a wall, apply a small upward movement impulse.
        if (spiderEnabled && player.horizontalCollision
                && (client.options.keyUp.isDown() || client.options.keyJump.isDown())) {
            Vec3 velocity = player.getDeltaMovement();
            player.setDeltaMovement(velocity.x, Math.max(velocity.y, 0.20), velocity.z);
        }

        // NoFall is deliberately client-side only; server-side fall validation remains authoritative.
        if (noFallEnabled) {
            player.fallDistance = 0.0;
        }

        if (autoSprintEnabled && (client.options.keyUp.isDown() || client.options.keyDown.isDown())) {
            player.setSprinting(true);
        }

        // AutoClicker: repeatedly attacks only the entity already under the normal crosshair.
        // It does not expand reach or select targets. Use only on servers where testing is authorized.
        if (autoClickerEnabled) {
            autoClickTicks++;
            if (autoClickTicks >= 2) { // 10 attempts per second at 20 client ticks/second
                autoClickTicks = 0;
                if (client.gameMode != null && client.hitResult instanceof EntityHitResult hit) {
                    Entity target = hit.getEntity();
                    client.gameMode.attack(player, target);
                    player.swing(InteractionHand.MAIN_HAND);
                }
            }
        } else {
            autoClickTicks = 0;
        }

        jumpWasDown = jumpDown;
    }

    private static void restoreGravity() {
        if (changedNoGravity && gravityOwner != null) {
            gravityOwner.setNoGravity(false);
        }
        changedNoGravity = false;
        gravityOwner = null;
    }

    private static void disableAll() {
        flyEnabled = false;
        speedEnabled = false;
        highJumpEnabled = false;
        spiderEnabled = false;
        noFallEnabled = false;
        autoSprintEnabled = false;
        autoClickerEnabled = false;
        autoClickTicks = 0;
    }
}
