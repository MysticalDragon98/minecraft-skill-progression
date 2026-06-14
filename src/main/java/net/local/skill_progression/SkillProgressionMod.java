package net.local.skill_progression;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SkillProgressionMod implements ModInitializer {
    public static final String MOD_ID = "skill-progression";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, blockEntity) -> {
            if (world.isClientSide()) {
                return;
            }

            SkillType skill = SkillMiningRules.matchingSkill(player, state);

            if (skill != null) {
                SkillProgressionState.addExperience(player, skill, SkillMiningRules.EXPERIENCE_PER_BLOCK);
            }
        });

        LOGGER.info("{} loaded", MOD_ID);
    }
}
