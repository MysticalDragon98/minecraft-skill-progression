package net.local.skill_progression;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SkillProgressionMod implements ModInitializer {
    public static final String MOD_ID = "skill-progression";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        SkillProgressionNetworking.registerPayloads();
        MobProgressionApplier.register();
        PlayerProgressionApplier.register();

        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, blockEntity) -> {
            if (world.isClientSide()) {
                return;
            }

            SkillType skill = SkillMiningRules.matchingSkill(player, state);

            if (skill != null) {
                SkillProgressionState.addExperience(player, skill, SkillMiningRules.EXPERIENCE_PER_BLOCK);
            }
        });

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
                SkillProgressionNetworking.sync(handler.getPlayer())
        );
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTickCount() % 40 == 0) {
                for (var player : server.getPlayerList().getPlayers()) {
                    SkillProgressionNetworking.sync(player);
                }
            }
        });

        LOGGER.info("{} loaded", MOD_ID);
    }
}
