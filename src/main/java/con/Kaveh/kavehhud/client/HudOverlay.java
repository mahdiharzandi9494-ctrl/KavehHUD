package com.kaveh.kavehhud.client;

import com.kaveh.kavehhud.KavehHUD;

import net.minecraft.client.Minecraft;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;

import net.minecraft.client.multiplayer.PlayerInfo;

@EventBusSubscriber(
    modid = KavehHUD.MOD_ID,
    bus = EventBusSubscriber.Bus.MOD,
    value = Dist.CLIENT
)
public final class HudOverlay {

    private static final int PANEL_BG = 0xC9101420;
    private static final int CARD_BG = 0xD91B2230;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int MUTED = 0xFF928F9D;

    private static final int CYAN = 0xFF62EAFF;
    private static final int BLUE = 0xFF0463FF;
    private static final int GREEN = 0xFF0EFF81;
    private static final int PURPLE = 0xFF9B55FF;
    private static final int ORANGE = 0xFFFF9605;
    private static final int RED = 0xFFFF5964;

    private static long lastFrameTime = 0L;
    private static double smoothFrameTime = 0.0;

    private static long lastEntityUpdate = 0L;
    private static int cachedEntityCount = 0;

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
            String.format(java.util.Locale.US, "%.1f ms", smoothFrameTime);

        String pingText = getPing(mc);

        int chunks = mc.level.getChunkSource().getLoadedChunksCount();

        int screenWidth = graphics.guiWidth();

        int panelWidth = 306;
        int panelHeight = 96;

        int panelX = 8;
        int panelY = 8;

        // Keep the panel inside small screens.
        if (screenWidth < panelWidth + 16) {
            panelX = 4;
            panelWidth = screenWidth - 8;
        }

        graphics.fill(
            panelX,
            panelY,
            panelX + panelWidth,
            panelY + panelHeight,
            PANEL_BG
        );

        // Top accent line
        graphics.fill(
            panelX,
            panelY,
            panelX + panelWidth,
            panelY + 2,
            CYAN
        );

        graphics.drawString(
            mc.font,
            "KAVEHHUD",
            panelX + 8,
            panelY + 5,
            WHITE,
            false
        );

        int gap = 6;
        int padding = 6;
        int cardWidth = (panelWidth - padding * 2 - gap * 2) / 3;
        int cardHeight = 34;

        int startX = panelX + padding;
        int startY = panelY + 20;

        drawCard(
            graphics, mc, startX, startY,
            cardWidth, cardHeight,
            "FPS", String.valueOf(fps), GREEN
        );

        drawCard(
            graphics, mc, startX + cardWidth + gap, startY,
            cardWidth, cardHeight,
            "FRAME TIME", frameText, CYAN
        );

        drawCard(
            graphics, mc, startX + (cardWidth + gap) * 2, startY,
            cardWidth, cardHeight,
            "RAM", ramText, PURPLE
        );

        int secondY = startY + cardHeight + 5;

        drawCard(
            graphics, mc, startX, secondY,
            cardWidth, cardHeight,
            "ENTITIES", String.valueOf(cachedEntityCount), ORANGE
        );

        drawCard(
            graphics, mc, startX + cardWidth + gap, secondY,
            cardWidth, cardHeight,
            "CHUNKS", String.valueOf(chunks), BLUE
        );

        drawCard(
            graphics, mc, startX + (cardWidth + gap) * 2, secondY,
            cardWidth, cardHeight,
            "SERVER PING", pingText, RED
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
            CARD_BG
        );

        graphics.fill(
            x, y,
            x + 2, y + height,
            accent
        );

        graphics.drawString(
            mc.font,
            label,
            x + 6,
            y + 4,
            MUTED,
            false
        );

        graphics.drawString(
            mc.font,
            value,
            x + 6,
            y + 17,
            WHITE,
            false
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

        if (now - lastEntityUpdate < 500) {
            return;
        }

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

        if (info == null) {
            return "--";
        }

        return info.getLatency() + " ms";
    }

    private static String formatMB(long bytes) {
        return String.valueOf(bytes / (1024L * 1024L));
    }
          }
  
