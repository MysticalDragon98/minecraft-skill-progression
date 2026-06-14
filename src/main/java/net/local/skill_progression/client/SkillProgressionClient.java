package net.local.skill_progression.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.local.skill_progression.SkillProgressionMod;
import net.local.skill_progression.SkillProgressionState;
import net.local.skill_progression.SkillProgressionState.SkillProgress;
import net.local.skill_progression.SkillType;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

public class SkillProgressionClient implements ClientModInitializer {
    private static final Identifier HUD_ID = Identifier.fromNamespaceAndPath(SkillProgressionMod.MOD_ID, "statistics_panel");
    private static final int PANEL_WIDTH = 144;
    private static final int PANEL_PADDING = 6;
    private static final int BAR_WIDTH = PANEL_WIDTH - PANEL_PADDING * 2;
    private static final int BAR_HEIGHT = 5;

    private static boolean statisticsPanelVisible;
    private static KeyMapping toggleStatisticsPanel;

    @Override
    public void onInitializeClient() {
        toggleStatisticsPanel = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.skill-progression.statistics_panel",
                InputConstants.Type.KEYSYM,
                InputConstants.KEY_K,
                KeyMapping.Category.GAMEPLAY
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleStatisticsPanel.consumeClick()) {
                statisticsPanelVisible = !statisticsPanelVisible;
            }
        });

        HudElementRegistry.attachElementAfter(VanillaHudElements.MISC_OVERLAYS, HUD_ID, SkillProgressionClient::renderStatisticsPanel);
    }

    private static void renderStatisticsPanel(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        Minecraft client = Minecraft.getInstance();

        if (!statisticsPanelVisible || client.player == null || client.options.hideGui) {
            return;
        }

        Font font = client.font;
        int rowHeight = font.lineHeight + BAR_HEIGHT + 6;
        int panelHeight = PANEL_PADDING * 2 + font.lineHeight + SkillType.values().length * rowHeight;
        int x = graphics.guiWidth() - PANEL_WIDTH - 8;
        int y = 8;

        graphics.fill(x, y, x + PANEL_WIDTH, y + panelHeight, 0xAA101820);
        graphics.outline(x, y, PANEL_WIDTH, panelHeight, 0xCCFFFFFF);
        graphics.text(font, "Estadisticas", x + PANEL_PADDING, y + PANEL_PADDING, 0xFFFFFFFF);

        int rowY = y + PANEL_PADDING + font.lineHeight + 6;
        for (SkillProgress skill : SkillProgressionState.skills(client.player)) {
            renderSkillRow(graphics, font, skill, x + PANEL_PADDING, rowY);
            rowY += rowHeight;
        }
    }

    private static void renderSkillRow(GuiGraphicsExtractor graphics, Font font, SkillProgress skill, int x, int y) {
        String label = skill.type().displayName() + " Nv. " + skill.level();
        int fillWidth = (int) Math.round(BAR_WIDTH * skill.progress());
        int barY = y + font.lineHeight + 2;

        graphics.text(font, label, x, y, 0xFFE8EDF4);
        graphics.fill(x, barY, x + BAR_WIDTH, barY + BAR_HEIGHT, 0xFF27313F);
        graphics.fill(x, barY, x + fillWidth, barY + BAR_HEIGHT, skill.type().color());
    }
}
