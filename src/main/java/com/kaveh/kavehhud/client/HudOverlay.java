
package com.kaveh.kavehhud.client;

import com.kaveh.kavehhud.KavehHUD;

import net.minecraft.client.Minecraft;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.multiplayer.PlayerInfo;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;

@EventBusSubscriber(
    modid = KavehHUD.MOD_ID,
    bus = EventBusSubscriber.Bus.MOD,
    value = Dist.CLIENT
)
public final class HudOverlay {

    private static final int PANEL = 0xE9161B29;
    private static final int CARD = 0xD9232B3B;
    private static final int BORDER = 0x554F5B70;

    private static final int WHITE = 0xFFFFFFFF;
    private static final int MUTED = 0xFF929BAE;

    private static final int CYAN = 0xFF62EAFF;
    private static final int BLUE = 0xFF287CFF;
    private static final int GREEN = 0xFF0EFF81;
    private static final int PURPLE = 0xFF9B55FF;
    private static final int ORANGE = 0xFFFF9605;
    private static final int RED = 0xFFFF5964;

    private static long lastFrameTime;
    private static double smoothFrameTime;

    private static long lastEntityUpdate;
    private static int cachedEntityCount;

    private HudOverlay() {
    }

    @SubscribeEvent
    public static void registerGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAboveAll(
            ResourceLocation.fromNamespaceAndPath(
                KavehHUD.MOD_ID,
                "performance_hud"
            ),
            HudOverlay::render
        );
    }

    private static void render(
        GuiGraphics graphics,
        DeltaTracker deltaTracker
    ) {
        Minecraft mc = Minecraft.getInstance();

        if (mc.options.hideGui) return;
        if (mc.player == null || mc.level == null) return;

        updateFrameTime();
        updateEntityCount(mc);

        int fps = mc.getFps();

        Runtime runtime = Runtime.getRuntime();
        long usedRam = runtime.totalMemory() - runtime.freeMemory();
        long maxRam = runtime.maxMemory();

        String ramText =
            formatMB(usedRam) + "/" + formatMB(maxRam) + " MB";

        String frameText =
            String.format(
                java.util.Locale.US,
                "%.1f ms",
                smoothFrameTime
            );

        String pingText = getPing(mc);

        int chunks = mc.level.getChunkSource().getLoadedChunksCount();

        int screenWidth = graphics.guiWidth();

        // Panel dimensions
        int panelWidth = Math.min(306, screenWidth - 8);
        int panelHeight = 170;

        // Position intentionally unchanged
        int panelX = 8;
        int panelY = 8;

        if (panelWidth < 200) return;

        // Main panel
        graphics.fill(
            panelX, panelY,
            panelX + panelWidth, panelY + panelHeight,
            PANEL
        );

        // Panel border
        graphics.fill(
            panelX, panelY,
            panelX + panelWidth, panelY + 1,
            CYAN
        );

        graphics.fill(
            panelX, panelY + panelHeight - 1,
            panelX + panelWidth, panelY + panelHeight,
            BORDER
        );

        // Header
        graphics.fill(
            panelX + 7, panelY + 7,
            panelX + 23, panelY + 23,
            CYAN
        );

        graphics.drawString(
            mc.font,
            "K",
            panelX + 12,
            panelY + 9,
            0xFF101722,
            false
        );

        graphics.drawString(
            mc.font,
            "KAVEH",
            panelX + 29,
            panelY + 9,
            WHITE,
            false
        );

        graphics.drawString(
            mc.font,
            "HUD",
            panelX + 65,
            panelY + 9,
            CYAN,
            false
        );

        // Live indicator
        graphics.fill(
            panelX + panelWidth - 48,
            panelY + 14,
            panelX + panelWidth - 44,
            panelY + 18,
            GREEN
        );

        graphics.drawString(
            mc.font,
            "LIVE",
            panelX + panelWidth - 39,
            panelY + 9,
            MUTED,
            false
        );

        // Cards
        int gap = 5;
        int padding = 7;

        int cardWidth =
            (panelWidth - padding * 2 - gap * 2) / 3;

        int cardHeight = 62;

        int startX = panelX + padding;
        int startY = panelY + 29;

        // FPS
        drawCard(
            graphics, mc,
            startX, startY,
            cardWidth, cardHeight,
            "FPS", String.valueOf(fps),
            GREEN
        );

        drawBars(
            graphics,
            startX + 8,
            startY + 43,
            cardWidth - 16,
            10,
            GREEN,
            fps
        );

        // Frame time
        int secondX = startX + cardWidth + gap;

        drawCard(
            graphics, mc,
            secondX, startY,
            cardWidth, cardHeight,
            "FRAME TIME", frameText,
            CYAN
        );

        drawBars(
            graphics,
            secondX + 8,
            startY + 43,
            cardWidth - 16,
            10,
            BLUE,
            (int) smoothFrameTime
        );

        // RAM
        int thirdX = startX + (cardWidth + gap) * 2;

        drawCard(
            graphics, mc,
            thirdX, startY,
            cardWidth, cardHeight,
            "RAM", ramText,
            PURPLE
        );

        drawProgress(
            graphics,
            thirdX + 7,
            startY + 46,
            cardWidth - 14,
            5,
            usedRam,
            maxRam,
            PURPLE
        );

        // Second row
        int secondY = startY + cardHeight + gap;

        // Entities
        drawCard(
            graphics, mc,
            startX, secondY,
            cardWidth, cardHeight,
            "ENTITIES",
            String.valueOf(cachedEntityCount),
            ORANGE
        );

        drawBars(
            graphics,
            startX + 8,
            secondY + 43,
            cardWidth - 16,
            10,
            PURPLE,
            cachedEntityCount
        );

        // Chunks
        drawCard(
            graphics, mc,
            secondX, secondY,
            cardWidth, cardHeight,
            "CHUNKS",
            String.valueOf(chunks),
            BLUE
        );

        drawProgress(
            graphics,
            secondX + 7,
            secondY + 46,
            cardWidth - 14,
            5,
            chunks,
            256,
            BLUE
        );

        // Ping
        drawCard(
            graphics, mc,
            thirdX, secondY,
            cardWidth, cardHeight,
            "PING",
            pingText,
            RED
        );

        drawPingIndicator(
            graphics,
            thirdX + cardWidth / 2,
            secondY + 45,
            RED
        );

        // Footer
        graphics.drawString(
            mc.font,
            "KAVEHHUD ENGINE",
            panelX + 8,
            panelY + 157,
            MUTED,
            false
        );

        graphics.drawString(
            mc.font,
            "MONITORING SYSTEM",
            panelX + panelWidth - 112,
            panelY + 157,
            MUTED,
            false
        );
    }

    private static void drawCard(
        GuiGraphics graphics,
        Minecraft mc,
        int x,
        int y,
        int width,
        int height,
        String label,
        String value,
        int accent
    ) {
        graphics.fill(
            x, y,
            x + width, y + height,
            CARD
        );

        // Thin card border
        graphics.fill(
            x, y,
            x + width, y + 1,
            BORDER
        );

        graphics.fill(
            x, y,
            x + 2, y + height,
            accent
        );

        graphics.drawString(
            mc.font,
            label,
            x + 7,
            y + 6,
            MUTED,
            false
        );

        graphics.drawString(
            mc.font,
            value,
            x + 7,
            y + 21,
            WHITE,
            false
        );
    }

    private static void drawBars(
        GuiGraphics graphics,
        int x,
        int y,
        int width,
        int height,
        int color,
        int seed
    ) {
        int count = 10;
        int barGap = 2;
        int barWidth = Math.max(
            2,
            (width - (count - 1) * barGap) / count
        );

        for (int i = 0; i < count; i++) {
            int variation =
                Math.abs((seed + i * 17) % 9);

            int barHeight = 3 + variation;

            int bx = x + i * (barWidth + barGap);

            graphics.fill(
                bx,
                y + height - barHeight,
                bx + barWidth,
                y + height,
                color
            );
        }
    }

    private static void drawProgress(
        GuiGraphics graphics,
        int x,
        int y,
        int width,
        int height,
        long value,
        long max,
        int color
    ) {
        graphics.fill(
            x, y,
            x + width, y + height,
            0xFF3A4353
        );

        if (max <= 0) return;

        double ratio = Math.max(
            0.0,
            Math.min(1.0, (double) value / max)
        );

        int filled = (int) (width * ratio);

        if (filled > 0) {
            graphics.fill(
                x, y,
                x + filled, y + height,
                color
            );
        }
    }

    private static void drawPingIndicator(
        GuiGraphics graphics,
        int centerX,
        int y,
        int color
    ) {
        graphics.fill(
            centerX - 3,
            y - 3,
            centerX + 3,
            y + 3,
            color
        );

        graphics.fill(
            centerX - 7,
            y - 7,
            centerX + 7,
            y - 6,
            0x554F5B70
        );
    }

    private static void updateFrameTime() {
        long now = System.nanoTime();

        if (lastFrameTime != 0L) {
            double current =
                (now - lastFrameTime) / 1_000_000.0;

            if (current > 0 && current < 1000) {
                smoothFrameTime =
                    smoothFrameTime == 0
                    ? current
                    : smoothFrameTime * 0.85 + current * 0.15;
            }
        }

        lastFrameTime = now;
    }

    private static void updateEntityCount(Minecraft mc) {
        long now = System.currentTimeMillis();

        if (now - lastEntityUpdate < 500) return;

        int count = 0;

        for (var entity : mc.level.entitiesForRendering()) {
            count++;
        }

        cachedEntityCount = count;
        lastEntityUpdate = now;
    }

    private static String getPing(Minecraft mc) {
        if (mc.getConnection() == null || mc.player == null) {
            return "--";
        }

        if (mc.hasSingleplayerServer()) {
            return "LOCAL";
        }

        PlayerInfo info =
            mc.getConnection().getPlayerInfo(mc.player.getUUID());

        if (info == null) return "--";

        return info.getLatency() + " ms";
    }

    private static String formatMB(long bytes) {
        return String.valueOf(bytes / (1024L * 1024L));
    }
}
                 
