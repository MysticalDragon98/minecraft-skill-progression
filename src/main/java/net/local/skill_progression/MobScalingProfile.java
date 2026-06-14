package net.local.skill_progression;

import net.minecraft.world.entity.EntityType;

public enum MobScalingProfile {
    ZOMBIE(EntityType.ZOMBIE, 1.00D, 0.030D, 1.00D, 0.35D, 1.00D, 0.60D),
    HUSK(EntityType.HUSK, 0.95D, 0.025D, 1.10D, 0.35D, 1.20D, 0.55D),
    DROWNED(EntityType.DROWNED, 1.00D, 0.015D, 1.00D, 0.30D, 1.00D, 0.70D),
    SKELETON(EntityType.SKELETON, 1.00D, 0.015D, 1.00D, 0.25D, 1.00D, 0.35D),
    CREEPER(EntityType.CREEPER, 1.00D, 0.020D, 1.00D, 0.00D, 1.00D, 0.45D),
    SPIDER(EntityType.SPIDER, 1.10D, 0.025D, 1.00D, 0.25D, 1.00D, 0.45D),
    CAVE_SPIDER(EntityType.CAVE_SPIDER, 1.15D, 0.020D, 0.80D, 0.22D, 0.70D, 0.35D),
    SLIME(EntityType.SLIME, 1.00D, 0.015D, 1.00D, 0.25D, 1.00D, 0.60D),
    WITCH(EntityType.WITCH, 1.00D, 0.010D, 1.00D, 0.25D, 1.00D, 0.45D),
    PHANTOM(EntityType.PHANTOM, 1.00D, 0.020D, 1.00D, 0.28D, 1.00D, 0.40D),
    ENDERMAN(EntityType.ENDERMAN, 1.10D, 0.015D, 1.20D, 0.35D, 1.50D, 0.55D),
    WARDEN(EntityType.WARDEN, 1.00D, 0.008D, 2.50D, 0.35D, 5.00D, 0.90D);

    private final EntityType<?> entityType;
    private final double speedInitialMultiplier;
    private final double speedGrowth;
    private final double attackInitialMultiplier;
    private final double attackGrowth;
    private final double healthInitialMultiplier;
    private final double healthGrowth;

    MobScalingProfile(
            EntityType<?> entityType,
            double speedInitialMultiplier,
            double speedGrowth,
            double attackInitialMultiplier,
            double attackGrowth,
            double healthInitialMultiplier,
            double healthGrowth
    ) {
        this.entityType = entityType;
        this.speedInitialMultiplier = speedInitialMultiplier;
        this.speedGrowth = speedGrowth;
        this.attackInitialMultiplier = attackInitialMultiplier;
        this.attackGrowth = attackGrowth;
        this.healthInitialMultiplier = healthInitialMultiplier;
        this.healthGrowth = healthGrowth;
    }

    public EntityType<?> entityType() {
        return entityType;
    }

    public double speedInitialMultiplier() {
        return speedInitialMultiplier;
    }

    public double speedGrowth() {
        return speedGrowth;
    }

    public double attackInitialMultiplier() {
        return attackInitialMultiplier;
    }

    public double attackGrowth() {
        return attackGrowth;
    }

    public double healthInitialMultiplier() {
        return healthInitialMultiplier;
    }

    public double healthGrowth() {
        return healthGrowth;
    }
}
