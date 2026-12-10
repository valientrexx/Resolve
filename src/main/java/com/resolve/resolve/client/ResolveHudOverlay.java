package com.resolve.resolve.client;

import com.resolve.resolve.ResolveMod;
import com.resolve.resolve.config.ResolveConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ResolveMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ResolveHudOverlay {
    private static final int BAR_WIDTH = 110;
    private static final int BAR_HEIGHT = 8;
    private static final int MARGIN_X = 10;
    private static final int MARGIN_Y = 10;

    private static final int COLOR_BG = 0xAA14161D;
    private static final int COLOR_BORDER = 0xFF3A4154;
    private static final int COLOR_FILL_NORMAL = 0xFF4CA8FF;
    private static final int COLOR_FILL_COMBAT = 0xFFFF8C38;
    private static final int COLOR_LOCKED = 0xFF6B2D38;
    private static final int COLOR_TEXT = 0xFFEAF2FF;

    public static final IGuiOverlay OVERLAY = ResolveHudOverlay::render;

    @SubscribeEvent
    public static void onRegisterOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAbove(VanillaGuiOverlay.HOTBAR.id(), "resolve_bar", OVERLAY);
    }

    private static void render(ForgeGui gui, GuiGraphics guiGraphics, float partialTick, int screenWidth, int screenHeight) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) {
            return;
        }

        double max = ClientResolveState.getMaxResolve();
        double effectiveMax = ClientResolveState.getEffectiveMaxResolve();
        double current = ClientResolveState.getCurrentResolve();
        boolean inCombat = ClientResolveState.isInCombat();

        int x = MARGIN_X;
        int y = screenHeight - MARGIN_Y - BAR_HEIGHT;

        guiGraphics.fill(x - 1, y - 1, x + BAR_WIDTH + 1, y + BAR_HEIGHT + 1, COLOR_BORDER);
        guiGraphics.fill(x, y, x + BAR_WIDTH, y + BAR_HEIGHT, COLOR_BG);

        if (max > 0.0) {
            int effectiveWidth = Math.max(0, Math.min(BAR_WIDTH, (int) Math.round((effectiveMax / max) * BAR_WIDTH)));
            int fillWidth = Math.max(0, Math.min(effectiveWidth, (int) Math.round((current / max) * BAR_WIDTH)));

            if (fillWidth > 0) {
                int fillColor = inCombat ? COLOR_FILL_COMBAT : COLOR_FILL_NORMAL;
                guiGraphics.fill(x, y, x + fillWidth, y + BAR_HEIGHT, fillColor);
            }

            if (effectiveWidth < BAR_WIDTH) {
                guiGraphics.fill(x + effectiveWidth, y, x + BAR_WIDTH, y + BAR_HEIGHT, COLOR_LOCKED);
            }
        }

        String label = String.format("Resolve: %d / %d", (int) Math.floor(current), (int) Math.floor(effectiveMax));
        if (inCombat) {
            label = label + " [Combat]";
        }
        if (ClientResolveState.isVigorActive()) {
            label = label + " [Vigor]";
        }
        label = label + String.format(" [Impact %d/%d | %d/%d]",
                ClientResolveState.getActiveImpactRings(),
                ClientResolveState.getImpactRings(),
                ClientResolveState.getImpactHitProgress(),
                ResolveConfig.getImpactHitsPerRing());
        guiGraphics.drawString(mc.font, label, x, y - 11, COLOR_TEXT, true);
    }
}
