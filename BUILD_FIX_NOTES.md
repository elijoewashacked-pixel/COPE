package com.apex.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;

/**
 * Custom-rendered APEX Client menu. The screen deliberately uses vanilla GUI
 * rendering only: no external UI libraries, native hooks, network clients, or
 * background services are introduced by the visual layer.
 */
public final class ApexClientScreen extends Screen {
    private static final int PANEL_WIDTH = 560;
    private static final int PANEL_HEIGHT = 410;
    private static final int CORNER_RADIUS = 12;

    private final Map<String, Float> hoverAmounts = new HashMap<>();
    private final Map<String, Long> clickUntil = new HashMap<>();
    private final List<HitTarget> hitTargets = new ArrayList<>();

    private int panelX;
    private int panelY;
    private int panelWidth;
    private int panelHeight;

    public ApexClientScreen() {
        super(Component.literal("Apex Client"));
    }

    @Override
    protected void init() {
        panelWidth = Math.min(PANEL_WIDTH, Math.max(300, this.width - 20));
        panelHeight = Math.min(PANEL_HEIGHT, Math.max(300, this.height - 20));
        panelX = (this.width - panelWidth) / 2;
        panelY = (this.height - panelHeight) / 2;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        long now = System.currentTimeMillis();
        Minecraft client = Minecraft.getInstance();
        boolean localSession = ApexClient.canToggle(client);
        hitTargets.clear();
        float compactScale = Math.min(1.0f, panelHeight / (float) PANEL_HEIGHT);

        graphics.fill(0, 0, this.width, this.height, 0xD9080D17);
        drawBackdropAccents(graphics, now);
        drawPanel(graphics, now);

        int pad = Math.max(15, Math.round(22 * compactScale));
        int contentX = panelX + pad;
        int contentWidth = panelWidth - pad * 2;

        drawHeader(graphics, mouseX, mouseY, now, localSession, contentX, contentWidth);

        int sectionY = panelY + Math.round(82 * compactScale);
        graphics.drawString(this.font, Component.literal("CLIENT MODULES"), contentX, sectionY, 0xFF9EACC0);
        graphics.drawString(this.font, Component.literal("LOCAL TEST SESSION"),
                panelX + panelWidth - pad - this.font.width("LOCAL TEST SESSION"), sectionY, 0xFF66778F);

        int gridY = panelY + Math.round(103 * compactScale);
        int gap = Math.max(8, Math.round(12 * compactScale));
        int colWidth = (contentWidth - gap) / 2;
        int rowHeight = Math.max(27, Math.round(32 * compactScale));
        int rowGap = Math.max(5, Math.round(7 * compactScale));

        drawModule(graphics, mouseX, mouseY, now, localSession,
                "fly", "Fly", "Local vertical movement test", contentX, gridY,
                colWidth, rowHeight, ApexClient::isFlyEnabled, ApexClient::toggleFly);
        drawModule(graphics, mouseX, mouseY, now, localSession,
                "speed", "Speed", "Local movement acceleration test", contentX + colWidth + gap, gridY,
                colWidth, rowHeight, ApexClient::isSpeedEnabled, ApexClient::toggleSpeed);
        drawModule(graphics, mouseX, mouseY, now, localSession,
                "high-jump", "High Jump", "Local jump impulse test", contentX, gridY + rowHeight + rowGap,
                colWidth, rowHeight, ApexClient::isHighJumpEnabled, ApexClient::toggleHighJump);
        drawModule(graphics, mouseX, mouseY, now, localSession,
                "spider", "Spider", "Wall-contact movement test", contentX + colWidth + gap, gridY + rowHeight + rowGap,
                colWidth, rowHeight, ApexClient::isSpiderEnabled, ApexClient::toggleSpider);
        drawModule(graphics, mouseX, mouseY, now, localSession,
                "nofall", "NoFall", "Client fall-distance test only", contentX, gridY + 2 * (rowHeight + rowGap),
                colWidth, rowHeight, ApexClient::isNoFallEnabled, ApexClient::toggleNoFall);
        drawModule(graphics, mouseX, mouseY, now, localSession,
                "auto-sprint", "AutoSprint", "Automatic sprint input", contentX + colWidth + gap,
                gridY + 2 * (rowHeight + rowGap), colWidth, rowHeight,
                ApexClient::isAutoSprintEnabled, ApexClient::toggleAutoSprint);
        drawModule(graphics, mouseX, mouseY, now, localSession,
                "auto-clicker", "AutoClicker", "Crosshair target only", contentX,
                gridY + 3 * (rowHeight + rowGap), colWidth, rowHeight,
                ApexClient::isAutoClickerEnabled, ApexClient::toggleAutoClicker);

        int testsTitleY = panelY + Math.round(274 * compactScale);
        graphics.drawString(this.font, Component.literal("APEX AC DETECTION TESTS"), contentX, testsTitleY, 0xFF9EACC0);
        graphics.drawString(this.font, Component.literal("3 AVAILABLE"),
                panelX + panelWidth - pad - this.font.width("3 AVAILABLE"), testsTitleY, 0xFF66778F);

        int testY = panelY + Math.round(296 * compactScale);
        int testGap = Math.max(6, Math.round(8 * compactScale));
        int testWidth = (contentWidth - testGap * 2) / 3;
        int testHeight = Math.max(26, Math.round(30 * compactScale));
        drawTestButton(graphics, mouseX, mouseY, now, localSession, "test-reach", "Reach", "Synthetic test",
                contentX, testY, testWidth, testHeight, "reach");
        drawTestButton(graphics, mouseX, mouseY, now, localSession, "test-click", "AutoClicker", "Synthetic test",
                contentX + testWidth + testGap, testY, testWidth, testHeight, "autoclicker");
        drawTestButton(graphics, mouseX, mouseY, now, localSession, "test-packet", "Packet Sanity", "Synthetic test",
                contentX + (testWidth + testGap) * 2, testY, testWidth, testHeight, "packet-sanity");

        drawFooter(graphics, contentX, contentWidth, localSession, compactScale);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private void drawBackdropAccents(GuiGraphics graphics, long now) {
        int accent = accentColor(now, 0.0f);
        int soft = withAlpha(accent, 34);
        graphics.fill(0, 0, this.width, 2, withAlpha(accent, 105));
        graphics.fill(0, this.height - 2, this.width, this.height, soft);
        graphics.fill(0, 0, 2, this.height, soft);
        graphics.fill(this.width - 2, 0, this.width, this.height, soft);
    }

    private void drawPanel(GuiGraphics graphics, long now) {
        int accent = accentColor(now, 0.0f);
        roundedRect(graphics, panelX - 1, panelY - 1, panelWidth + 2, panelHeight + 2,
                CORNER_RADIUS + 1, withAlpha(accent, 95));
        roundedRect(graphics, panelX, panelY, panelWidth, panelHeight, CORNER_RADIUS, 0xFF111A29);
        roundedRect(graphics, panelX + 1, panelY + 1, panelWidth - 2, panelHeight - 2,
                CORNER_RADIUS - 1, 0xF90B111C);

        int lineY = panelY + 66;
        for (int i = 0; i < 24; i++) {
            float hue = (hue(now) + i / 24.0f * 0.22f) % 1.0f;
            int color = withAlpha(hsv(hue, 0.78f, 1.0f), 160);
            int x1 = panelX + 18 + (panelWidth - 36) * i / 24;
            int x2 = panelX + 18 + (panelWidth - 36) * (i + 1) / 24;
            graphics.fill(x1, lineY, Math.max(x1 + 1, x2), lineY + 2, color);
        }
    }

    private void drawHeader(GuiGraphics graphics, int mouseX, int mouseY, long now, boolean localSession, int contentX, int contentWidth) {
        int accent = accentColor(now, 0.0f);
        graphics.drawString(this.font, Component.literal("APEX"), contentX, panelY + 18, 0xFFFFFFFF);
        int apexWidth = this.font.width("APEX");
        graphics.drawString(this.font, Component.literal("CLIENT"), contentX + apexWidth + 7,
                panelY + 18, accent);
        graphics.drawString(this.font, Component.literal("VISUAL GAMEPLAY TEST CLIENT"),
                contentX, panelY + 39, 0xFF8191A8);

        String badgeText = localSession ? "LOCAL SESSION" : "LOCKED • LOCALHOST ONLY";
        int badgeWidth = this.font.width(badgeText) + 18;
        int badgeX = panelX + panelWidth - Math.max(15, (panelWidth - contentWidth) / 2) - badgeWidth;
        roundedRect(graphics, badgeX, panelY + 17, badgeWidth, 22, 8,
                localSession ? withAlpha(accent, 48) : 0x66394A60);
        graphics.drawCenteredString(this.font, Component.literal(badgeText), badgeX + badgeWidth / 2,
                panelY + 24, localSession ? accent : 0xFF9AA8BA);

        int closeX = panelX + panelWidth - 39;
        int closeY = panelY + 43;
        boolean closeHover = inside(mouseX, mouseY, closeX, closeY, 22, 18);
        roundedRect(graphics, closeX, closeY, 22, 18, 6, closeHover ? 0xFF3B2734 : 0xFF1B2636);
        graphics.drawCenteredString(this.font, Component.literal("×"), closeX + 11, closeY + 4,
                closeHover ? 0xFFFF8FA8 : 0xFF8493A8);
        hitTargets.add(new HitTarget("close", closeX, closeY, 22, 18, true, this::onClose));
    }

    private void drawModule(GuiGraphics graphics, int mouseX, int mouseY, long now, boolean localSession,
                           String id, String label, String description, int x, int y, int width, int height,
                           BooleanSupplier enabled, Runnable toggle) {
        boolean active = enabled.getAsBoolean();
        boolean hovered = inside(mouseX, mouseY, x, y, width, height);
        float hover = animateHover(id, hovered);
        float press = pressAmount(id, now);
        int accent = accentColor(now, hover * 0.14f);
        int drawY = y + (press > 0.0f ? 1 : 0);

        drawButtonSurface(graphics, x, drawY, width, height, hover, press, accent,
                active, localSession);

        int textColor = localSession ? 0xFFF0F4FA : 0xFF78869A;
        graphics.drawString(this.font, Component.literal(label), x + 11, drawY + 5, textColor);
        String detail = trimToWidth(description, width - 66);
        graphics.drawString(this.font, Component.literal(detail), x + 11, drawY + height - 10, 0xFF8999AF);

        int pillWidth = 38;
        int pillHeight = 17;
        int pillX = x + width - pillWidth - 9;
        int pillY = drawY + (height - pillHeight) / 2;
        roundedRect(graphics, pillX, pillY, pillWidth, pillHeight, 8,
                active ? withAlpha(accent, 190) : 0xFF273448);
        int dotX = active ? pillX + pillWidth - 12 : pillX + 4;
        roundedRect(graphics, dotX, pillY + 4, 9, 9, 5, 0xFFF6F8FC);

        hitTargets.add(new HitTarget(id, x, y, width, height, localSession, () -> {
            toggle.run();
            if (!localSession) showLocalOnlyMessage();
        }));
    }

    private void drawTestButton(GuiGraphics graphics, int mouseX, int mouseY, long now, boolean localSession,
                                String id, String label, String description, int x, int y,
                                int width, int height, String checkId) {
        boolean hovered = inside(mouseX, mouseY, x, y, width, height);
        float hover = animateHover(id, hovered);
        float press = pressAmount(id, now);
        int accent = accentColor(now, hover * 0.18f);
        drawButtonSurface(graphics, x, y + (press > 0.0f ? 1 : 0), width, height,
                hover, press, accent, false, localSession);
        graphics.drawCenteredString(this.font, Component.literal(trimToWidth(label, width - 10)),
                x + width / 2, y + 4, localSession ? 0xFFEAF1FA : 0xFF77869A);
        graphics.drawCenteredString(this.font, Component.literal(description),
                x + width / 2, y + height - 9, 0xFF8797AC);
        hitTargets.add(new HitTarget(id, x, y, width, height, localSession,
                () -> sendTest(checkId)));
    }

    private void drawButtonSurface(GuiGraphics graphics, int x, int y, int width, int height,
                                   float hover, float press, int accent, boolean active, boolean available) {
        if (hover > 0.02f || active) {
            roundedRect(graphics, x - 1, y - 1, width + 2, height + 2, 9,
                    withAlpha(accent, Math.round(28 + hover * 65 + (active ? 25 : 0))));
        }
        int base = available ? 0xFF182436 : 0xFF151D29;
        int highlight = available ? 0xFF26364C : 0xFF1D2735;
        int fill = mix(base, highlight, Math.min(1.0f, hover * 0.78f + press * 0.15f));
        roundedRect(graphics, x, y, width, height, 8, active ? mix(fill, accent, 0.17f) : fill);
        int border = active ? accent : withAlpha(0xFF8094AF, Math.round(45 + hover * 85));
        roundedRect(graphics, x, y, width, 2, 1, border);
        if (!available) {
            graphics.fill(x + 8, y + height - 3, x + width - 8, y + height - 2, 0x554E6078);
        }
    }

    private void drawFooter(GuiGraphics graphics, int contentX, int contentWidth,
                            boolean localSession, float compactScale) {
        int y = panelY + panelHeight - Math.round(29 * compactScale);
        int statusColor = localSession ? 0xFF54D6A0 : 0xFFFFC36B;
        roundedRect(graphics, contentX, y + 1, 7, 7, 4, statusColor);
        String status = localSession
                ? "READY • GAMEPLAY MODULES AVAILABLE ON LOCALHOST"
                : "CONNECT TO YOUR OWN LOCAL SERVER TO UNLOCK MODULES";
        graphics.drawString(this.font, Component.literal(trimToWidth(status, contentWidth - 18)),
                contentX + 13, y, 0xFF9AA9BC);
        String version = "APEX CLIENT 0.3.1-ALPHA";
        graphics.drawString(this.font, Component.literal(version),
                panelX + panelWidth - Math.max(15, (panelWidth - contentWidth) / 2) - this.font.width(version),
                y, 0xFF64748A);
    }

    private void sendTest(String checkId) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.getConnection() == null) return;
        if (!ApexClient.isLoopbackServer(client)) {
            showLocalOnlyMessage();
            return;
        }
        client.getConnection().sendCommand("apexac test " + checkId);
        client.player.displayClientMessage(Component.literal(
                "Sent local synthetic APEX AC test: " + checkId), false);
    }

    private void showLocalOnlyMessage() {
        Minecraft client = Minecraft.getInstance();
        if (client.player != null) {
            client.player.displayClientMessage(Component.literal(
                    "Apex Client modules are locked to localhost / 127.0.0.1 / ::1."), false);
        }
    }

    private float animateHover(String id, boolean hovered) {
        float current = hoverAmounts.getOrDefault(id, 0.0f);
        float target = hovered ? 1.0f : 0.0f;
        float next = current + (target - current) * 0.24f;
        if (Math.abs(next - target) < 0.01f) next = target;
        hoverAmounts.put(id, next);
        return next;
    }

    private float pressAmount(String id, long now) {
        long remaining = clickUntil.getOrDefault(id, 0L) - now;
        return Math.max(0.0f, Math.min(1.0f, remaining / 170.0f));
    }

    private static void roundedRect(GuiGraphics graphics, int x, int y, int width, int height,
                                    int radius, int color) {
        if (width <= 0 || height <= 0) return;
        int r = Math.max(0, Math.min(radius, Math.min(width, height) / 2));
        if (r == 0) {
            graphics.fill(x, y, x + width, y + height, color);
            return;
        }
        graphics.fill(x + r, y, x + width - r, y + height, color);
        graphics.fill(x, y + r, x + width, y + height - r, color);
        for (int row = 0; row < r; row++) {
            int dy = r - row;
            int inset = r - (int) Math.sqrt(Math.max(0, r * r - dy * dy));
            graphics.fill(x + inset, y + row, x + width - inset, y + row + 1, color);
            graphics.fill(x + inset, y + height - row - 1,
                    x + width - inset, y + height - row, color);
        }
    }

    private static int accentColor(long now, float hueOffset) {
        return hsv((hue(now) + hueOffset) % 1.0f, 0.72f, 1.0f);
    }

    private static float hue(long now) {
        return (now % 18000L) / 18000.0f;
    }

    private static int hsv(float hue, float saturation, float value) {
        float h = (hue - (float) Math.floor(hue)) * 6.0f;
        int sector = (int) h;
        float fraction = h - sector;
        float p = value * (1.0f - saturation);
        float q = value * (1.0f - saturation * fraction);
        float t = value * (1.0f - saturation * (1.0f - fraction));
        float r, g, b;
        switch (sector) {
            case 0 -> { r = value; g = t; b = p; }
            case 1 -> { r = q; g = value; b = p; }
            case 2 -> { r = p; g = value; b = t; }
            case 3 -> { r = p; g = q; b = value; }
            case 4 -> { r = t; g = p; b = value; }
            default -> { r = value; g = p; b = q; }
        }
        return 0xFF000000 | ((int) (r * 255) << 16) | ((int) (g * 255) << 8) | (int) (b * 255);
    }

    private static int withAlpha(int color, int alpha) {
        return (Math.max(0, Math.min(255, alpha)) << 24) | (color & 0x00FFFFFF);
    }

    private static int mix(int first, int second, float amount) {
        float t = Math.max(0.0f, Math.min(1.0f, amount));
        int a = (int) (((first >>> 24) & 255) * (1 - t) + ((second >>> 24) & 255) * t);
        int r = (int) (((first >>> 16) & 255) * (1 - t) + ((second >>> 16) & 255) * t);
        int g = (int) (((first >>> 8) & 255) * (1 - t) + ((second >>> 8) & 255) * t);
        int b = (int) ((first & 255) * (1 - t) + (second & 255) * t);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    private String trimToWidth(String text, int maxWidth) {
        if (maxWidth <= 0) return "";
        if (this.font.width(text) <= maxWidth) return text;
        String ellipsis = "…";
        String value = text;
        while (!value.isEmpty() && this.font.width(value + ellipsis) > maxWidth) {
            value = value.substring(0, value.length() - 1);
        }
        return value + ellipsis;
    }

    private static boolean inside(double mouseX, double mouseY, int x, int y, int width, int height) {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        // Minecraft 1.21.11 passes a MouseButtonEvent rather than the legacy
        // (mouseX, mouseY, button) tuple.
        if (event.button() != 0) return super.mouseClicked(event, doubleClick);

        double mouseX = event.x();
        double mouseY = event.y();
        for (int i = hitTargets.size() - 1; i >= 0; i--) {
            HitTarget target = hitTargets.get(i);
            if (inside(mouseX, mouseY, target.x(), target.y(), target.width(), target.height())) {
                long now = System.currentTimeMillis();
                clickUntil.put(target.id(), now + 170L);
                if (target.available()) {
                    target.action().run();
                } else {
                    showLocalOnlyMessage();
                }
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public void onClose() {
        hoverAmounts.clear();
        clickUntil.clear();
        hitTargets.clear();
        super.onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private record HitTarget(String id, int x, int y, int width, int height,
                             boolean available, Runnable action) { }
}
