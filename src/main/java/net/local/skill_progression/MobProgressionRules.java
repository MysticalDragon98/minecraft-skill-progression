package net.local.skill_progression;

import net.minecraft.world.entity.LivingEntity;

public final class MobProgressionRules {
    private static final int BASE_LEVEL = 1;
    private static final double DISTANCE_SCALE = 500.0D;
    private static final double LEVEL_SCALE = 3.0D;
    private static final double DISTANCE_EXPONENT = 0.65D;
    private static final double MOB_FACTOR_EXPONENT = 0.85D;

    private MobProgressionRules() {
    }

    public static int levelFor(LivingEntity entity) {
        double distance = Math.sqrt(entity.getX() * entity.getX() + entity.getZ() * entity.getZ());
        return BASE_LEVEL + (int) Math.floor(LEVEL_SCALE * Math.pow(distance / DISTANCE_SCALE, DISTANCE_EXPONENT));
    }

    public static double levelFactor(int level) {
        return Math.pow(Math.max(0, level - 1), MOB_FACTOR_EXPONENT);
    }

    public static double scaledStat(double baseStat, double initialMultiplier, double growth, int level) {
        return baseStat * (initialMultiplier + growth * levelFactor(level));
    }

    public static double healthMultiplier(MobScalingProfile profile, int level) {
        return profile.healthInitialMultiplier() + profile.healthGrowth() * levelFactor(level);
    }

    public static double attackMultiplier(MobScalingProfile profile, int level) {
        return profile.attackInitialMultiplier() + profile.attackGrowth() * levelFactor(level);
    }

    public static double speedMultiplier(MobScalingProfile profile, int level) {
        return profile.speedInitialMultiplier() + profile.speedGrowth() * levelFactor(level);
    }

    public static double rangeMultiplier(MobScalingProfile profile, int level) {
        return profile.rangeInitialMultiplier() + profile.rangeGrowth() * levelFactor(level);
    }

    public static double knockbackBonus(MobScalingProfile profile, int level) {
        return profile.knockbackGrowth() * levelFactor(level);
    }

    public static double armorBonus(MobScalingProfile profile, int level) {
        return profile.armorGrowth() * levelFactor(level);
    }
}
