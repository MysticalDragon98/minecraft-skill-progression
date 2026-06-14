package net.local.skill_progression;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SkillProgressionMod implements ModInitializer {
    public static final String MOD_ID = "skill-progression";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("{} loaded", MOD_ID);
    }
}
