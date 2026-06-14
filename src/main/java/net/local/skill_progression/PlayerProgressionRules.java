package net.local.skill_progression;

public final class PlayerProgressionRules {
    private static final double PLAYER_FACTOR_EXPONENT = 0.75D;
    private static final double REQUIRED_XP_BASE = 100.0D;
    private static final double REQUIRED_XP_EXPONENT = 1.45D;

    private PlayerProgressionRules() {
    }

    public static double requiredExperienceForNextLevel(int level) {
        return REQUIRED_XP_BASE * Math.pow(Math.max(1, level), REQUIRED_XP_EXPONENT);
    }

    public static double levelFactor(int level) {
        return Math.pow(Math.max(0, level - 1), PLAYER_FACTOR_EXPONENT);
    }

    public static double maxHealthMultiplier(int level) {
        return 1.0D + 0.18D * levelFactor(level);
    }

    public static double meleeDamageMultiplier(int level) {
        return 1.0D + 0.16D * levelFactor(level);
    }

    public static double rangedDamageMultiplier(int level) {
        return 1.0D + 0.12D * levelFactor(level);
    }

    public static double naturalDefense(int level) {
        return 0.02D * levelFactor(level);
    }

    public static double regenerationMultiplier(int level) {
        return 1.0D + 0.06D * levelFactor(level);
    }

    public static double speedMultiplier(int level) {
        return 1.0D + 0.015D * levelFactor(level);
    }

    public static double knockbackResistance(int level) {
        return 0.015D * levelFactor(level);
    }

    public static double lootBonus(int level) {
        return 0.025D * levelFactor(level);
    }

    public static double hunterDamageBonus(int playerLevel, int mobLevel, boolean boss) {
        if (boss || playerLevel < 30 || playerLevel <= mobLevel) {
            return 0.0D;
        }

        return Math.min(0.20D, (playerLevel - mobLevel) * 0.01D);
    }

    public static float negativeEffectDurationMultiplier(int level, boolean poison, boolean wither, boolean slowness, boolean weakness, boolean darkness) {
        float multiplier = 1.0F;

        if (level >= 25 && slowness) {
            multiplier *= 0.90F;
        }

        if (level >= 40) {
            if (poison || wither || weakness || darkness) {
                multiplier *= 0.90F;
            }

            if (slowness) {
                multiplier *= 0.85F;
            }
        }

        return multiplier;
    }

    public static double mobKillExperience(int playerLevel, int mobLevel, double baseExperience) {
        return baseExperience * levelDifferenceMultiplier(playerLevel, mobLevel);
    }

    public static double levelDifferenceMultiplier(int playerLevel, int mobLevel) {
        int difference = mobLevel - playerLevel;

        if (difference >= 10) {
            return 2.0D;
        }

        if (difference >= 5) {
            return 1.5D;
        }

        if (difference <= -10) {
            return 0.1D;
        }

        if (difference <= -5) {
            return 0.4D;
        }

        return 1.0D;
    }
}
