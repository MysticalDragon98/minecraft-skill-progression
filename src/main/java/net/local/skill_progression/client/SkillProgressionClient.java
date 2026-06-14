package net.local.skill_progression.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.local.skill_progression.MobProgressionRules;
import net.local.skill_progression.MobScalingProfile;
import net.local.skill_progression.SkillProgressionMod;
import net.local.skill_progression.SkillProgressionNetworking;
import net.local.skill_progression.SkillProgressionState;
import net.local.skill_progression.SkillProgressionState.SkillProgress;
import net.local.skill_progression.SkillType;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public class SkillProgressionClient implements ClientModInitializer {
    private static final Identifier HUD_ID = Identifier.fromNamespaceAndPath(SkillProgressionMod.MOD_ID, "statistics_panel");
    private static final Identifier TARGET_HUD_ID = Identifier.fromNamespaceAndPath(SkillProgressionMod.MOD_ID, "target_progression_panel");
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

        ClientPlayNetworking.registerGlobalReceiver(SkillProgressionNetworking.SkillSyncPayload.TYPE, (payload, context) ->
                context.client().execute(() -> SkillProgressionState.applyClientSnapshot(payload.skills()))
        );
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            statisticsPanelVisible = false;
            SkillProgressionState.resetClientSnapshot();
        });

        HudElementRegistry.attachElementAfter(VanillaHudElements.MISC_OVERLAYS, HUD_ID, SkillProgressionClient::renderStatisticsPanel);
        HudElementRegistry.attachElementAfter(VanillaHudElements.MISC_OVERLAYS, TARGET_HUD_ID, SkillProgressionClient::renderTargetPanel);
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

    private static void renderTargetPanel(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        Minecraft client = Minecraft.getInstance();

        if (client.player == null || client.options.hideGui || SkillProgressionState.level(client.player, SkillType.PLAYER_LEVEL) < 5) {
            return;
        }

        HitResult hit = client.hitResult;
        if (!(hit instanceof EntityHitResult entityHit)) {
            return;
        }

        Entity entity = entityHit.getEntity();
        if (!(entity instanceof LivingEntity living) || entity == client.player) {
            return;
        }

        Font font = client.font;
        int mobLevel = MobProgressionRules.levelFor(living);
        int playerLevel = SkillProgressionState.level(client.player, SkillType.PLAYER_LEVEL);
        String name = living.getName().getString() + " Nivel " + mobLevel;
        String health = "HP " + Math.round(living.getHealth()) + " / " + Math.round(living.getMaxHealth());
        String threat = mobLevel >= playerLevel + 10 ? "Amenaza alta" : null;
        String perk = MobScalingProfile.profileFor(living)
                .map(profile -> profile.firstUnlockedPerk(mobLevel))
                .orElse(null);
        int width = Math.max(font.width(name), font.width(health));

        if (threat != null) {
            width = Math.max(width, font.width(threat));
        }

        if (perk != null) {
            width = Math.max(width, font.width("Perk: " + perk));
        }

        int lines = 2 + (threat == null ? 0 : 1) + (perk == null ? 0 : 1);
        int panelWidth = width + PANEL_PADDING * 2;
        int panelHeight = PANEL_PADDING * 2 + lines * (font.lineHeight + 2);
        int x = (graphics.guiWidth() - panelWidth) / 2;
        int y = graphics.guiHeight() / 2 + 18;

        graphics.fill(x, y, x + panelWidth, y + panelHeight, 0xAA101820);
        graphics.outline(x, y, panelWidth, panelHeight, 0xCCFFFFFF);
        graphics.text(font, name, x + PANEL_PADDING, y + PANEL_PADDING, 0xFFFFFFFF);
        graphics.text(font, health, x + PANEL_PADDING, y + PANEL_PADDING + font.lineHeight + 2, 0xFFFF6B6B);

        int textY = y + PANEL_PADDING + (font.lineHeight + 2) * 2;
        if (perk != null) {
            graphics.text(font, "Perk: " + perk, x + PANEL_PADDING, textY, 0xFFE8EDF4);
            textY += font.lineHeight + 2;
        }

        if (threat != null) {
            graphics.text(font, threat, x + PANEL_PADDING, textY, 0xFFFFD43B);
        }
    }
}
