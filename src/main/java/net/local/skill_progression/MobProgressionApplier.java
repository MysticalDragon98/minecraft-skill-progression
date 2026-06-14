package net.local.skill_progression;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.local.skill_progression.MobScalingProfile.MobRole;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class MobProgressionApplier {
    private static final String HEALTH_INITIALIZED_TAG = "skill_progression_health_initialized";
    private static final Identifier MOB_HEALTH_ID = Identifier.fromNamespaceAndPath(SkillProgressionMod.MOD_ID, "mob_health");
    private static final Identifier MOB_ATTACK_ID = Identifier.fromNamespaceAndPath(SkillProgressionMod.MOD_ID, "mob_attack");
    private static final Identifier MOB_SPEED_ID = Identifier.fromNamespaceAndPath(SkillProgressionMod.MOD_ID, "mob_speed");
    private static final Identifier MOB_RANGE_ID = Identifier.fromNamespaceAndPath(SkillProgressionMod.MOD_ID, "mob_range");
    private static final Identifier MOB_KNOCKBACK_ID = Identifier.fromNamespaceAndPath(SkillProgressionMod.MOD_ID, "mob_knockback");
    private static final Identifier MOB_KNOCKBACK_RESISTANCE_ID = Identifier.fromNamespaceAndPath(SkillProgressionMod.MOD_ID, "mob_knockback_resistance");
    private static final Identifier MOB_ARMOR_ID = Identifier.fromNamespaceAndPath(SkillProgressionMod.MOD_ID, "mob_armor");

    private MobProgressionApplier() {
    }

    public static void register() {
        ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> {
            if (entity instanceof LivingEntity living) {
                applyScaling(living);
            }
        });
        ServerTickEvents.END_LEVEL_TICK.register(MobProgressionApplier::tickLevel);
        ServerLivingEntityEvents.AFTER_DAMAGE.register(MobProgressionApplier::afterDamage);
        ServerLivingEntityEvents.AFTER_DEATH.register(MobProgressionApplier::afterDeath);
    }

    public static void applyScaling(LivingEntity entity) {
        if (entity instanceof Player) {
            return;
        }

        MobScalingProfile.profileFor(entity).ifPresent(profile -> {
            int level = MobProgressionRules.levelFor(entity);
            applyMultiplier(entity, Attributes.MAX_HEALTH, MOB_HEALTH_ID, MobProgressionRules.healthMultiplier(profile, level) - 1.0D);
            applyMultiplier(entity, Attributes.ATTACK_DAMAGE, MOB_ATTACK_ID, MobProgressionRules.attackMultiplier(profile, level) - 1.0D);
            applyMultiplier(entity, Attributes.MOVEMENT_SPEED, MOB_SPEED_ID, MobProgressionRules.speedMultiplier(profile, level) - 1.0D);
            applyMultiplier(entity, Attributes.FOLLOW_RANGE, MOB_RANGE_ID, MobProgressionRules.rangeMultiplier(profile, level) - 1.0D);
            applyValue(entity, Attributes.ATTACK_KNOCKBACK, MOB_KNOCKBACK_ID, MobProgressionRules.knockbackBonus(profile, level));
            applyValue(entity, Attributes.KNOCKBACK_RESISTANCE, MOB_KNOCKBACK_RESISTANCE_ID, Math.min(0.85D, MobProgressionRules.knockbackBonus(profile, level)));
            applyValue(entity, Attributes.ARMOR, MOB_ARMOR_ID, MobProgressionRules.armorBonus(profile, level) * 10.0D);

            if (!entity.entityTags().contains(HEALTH_INITIALIZED_TAG)) {
                entity.setHealth(entity.getMaxHealth());
                entity.addTag(HEALTH_INITIALIZED_TAG);
            }
        });
    }

    private static void tickLevel(ServerLevel level) {
        if (level.getServer().getTickCount() % 20 != 0) {
            return;
        }

        for (Entity entity : level.getAllEntities()) {
            if (entity instanceof LivingEntity living && !(living instanceof Player)) {
                applyScaling(living);
                tickPerks(level, living);
            }
        }
    }

    private static void tickPerks(ServerLevel level, LivingEntity entity) {
        MobScalingProfile.profileFor(entity).ifPresent(profile -> {
            int mobLevel = MobProgressionRules.levelFor(entity);

            if (mobLevel >= 5 && profile.hasRole(MobRole.TANK)) {
                entity.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 45, 0, true, false));
            }

            if (mobLevel >= 5 && profile.hasRole(MobRole.FAST)) {
                entity.addEffect(new MobEffectInstance(MobEffects.SPEED, 45, mobLevel >= 35 ? 1 : 0, true, false));
            }

            if (mobLevel >= 20 && profile.hasRole(MobRole.CONTROL)) {
                entity.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 45, 0, true, false));
            }

            if (mobLevel >= 20 && profile.hasRole(MobRole.HORDE) && entity instanceof Mob mob && mob.getTarget() != null) {
                empowerNearbyAllies(level, entity, mob.getTarget());
            }

            if (mobLevel >= 35 && profile.hasRole(MobRole.RANGED)) {
                entity.addEffect(new MobEffectInstance(MobEffects.SPEED, 45, 0, true, false));
            }

            if (mobLevel >= 35 && profile.hasRole(MobRole.CONTROL) && level.getLightLevelDependentMagicValue(entity.blockPosition()) < 0.25F) {
                entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 45, 0, true, false));
            }
        });
    }

    private static void afterDamage(LivingEntity victim, DamageSource source, float baseDamage, float damageTaken, boolean blocked) {
        if (blocked || !(source.getEntity() instanceof LivingEntity attacker) || attacker instanceof Player) {
            return;
        }

        MobScalingProfile.profileFor(attacker).ifPresent(profile -> {
            int mobLevel = MobProgressionRules.levelFor(attacker);

            if (victim instanceof Player && mobLevel >= 10 && profile.hasRole(MobRole.CONTROL)) {
                victim.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 0));
            }

            if (victim instanceof Player && mobLevel >= 20 && profile.hasRole(MobRole.CONTROL)) {
                victim.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0));
            }

            if (victim instanceof Player && mobLevel >= 20 && profile.hasRole(MobRole.HORDE) && attacker.level() instanceof ServerLevel level) {
                empowerNearbyAllies(level, attacker, victim);
            }

            if (victim instanceof Player && mobLevel >= 35 && (profile == MobScalingProfile.WARDEN || profile.hasRole(MobRole.CONTROL))) {
                victim.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0));
            }

            double knockback = MobProgressionRules.knockbackBonus(profile, mobLevel);
            if (knockback > 0.0D) {
                victim.knockback(knockback, attacker.getX() - victim.getX(), attacker.getZ() - victim.getZ());
            }
        });
    }

    private static void afterDeath(LivingEntity killed, DamageSource source) {
        if (killed instanceof Player || !(killed.level() instanceof ServerLevel level)) {
            return;
        }

        MobScalingProfile.profileFor(killed).ifPresent(profile -> {
            int mobLevel = MobProgressionRules.levelFor(killed);

            if (mobLevel >= 50 && profile.hasRole(MobRole.HORDE) && !profile.isBoss() && killed.getRandom().nextFloat() < 0.35F) {
                spawnReinforcement(level, killed);
            }

            if (mobLevel >= 50 && profile.hasRole(MobRole.CONTROL)) {
                for (LivingEntity nearby : nearbyLiving(level, killed, 4.0D)) {
                    if (nearby instanceof Player) {
                        nearby.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 0));
                    }
                }
            }

            if (mobLevel >= 50 && profile.hasRole(MobRole.EXPLOSIVE)) {
                level.explode(killed, killed.getX(), killed.getY(), killed.getZ(), 1.5F, false, Level.ExplosionInteraction.MOB);
            }
        });
    }

    private static void empowerNearbyAllies(ServerLevel level, LivingEntity source, LivingEntity target) {
        for (LivingEntity nearby : nearbyLiving(level, source, 12.0D)) {
            if (nearby == source || nearby instanceof Player || nearby.getType() != source.getType()) {
                continue;
            }

            nearby.addEffect(new MobEffectInstance(MobEffects.SPEED, 80, 0, true, false));
            nearby.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 80, 0, true, false));

            if (nearby instanceof Mob mob) {
                mob.setTarget(target);
            }
        }
    }

    private static Iterable<LivingEntity> nearbyLiving(ServerLevel level, LivingEntity source, double radius) {
        AABB area = source.getBoundingBox().inflate(radius);
        return level.getEntities(source, area, entity -> entity instanceof LivingEntity)
                .stream()
                .map(entity -> (LivingEntity) entity)
                .toList();
    }

    private static void spawnReinforcement(ServerLevel level, LivingEntity source) {
        EntityType<?> type = source.getType();
        Entity spawned = type.spawn(level, source.blockPosition(), EntitySpawnReason.REINFORCEMENT);

        if (spawned instanceof LivingEntity living) {
            Vec3 offset = new Vec3(
                    source.getRandom().nextDouble() * 2.0D - 1.0D,
                    0.0D,
                    source.getRandom().nextDouble() * 2.0D - 1.0D
            );
            living.teleportTo(source.getX() + offset.x, source.getY(), source.getZ() + offset.z);
            applyScaling(living);
            living.setHealth(Math.max(1.0F, living.getMaxHealth() * 0.35F));
        }
    }

    private static void applyMultiplier(LivingEntity entity, Holder<Attribute> attribute, Identifier id, double amount) {
        applyModifier(entity, attribute, id, amount, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    }

    private static void applyValue(LivingEntity entity, Holder<Attribute> attribute, Identifier id, double amount) {
        applyModifier(entity, attribute, id, amount, AttributeModifier.Operation.ADD_VALUE);
    }

    private static void applyModifier(
            LivingEntity entity,
            Holder<Attribute> attribute,
            Identifier id,
            double amount,
            AttributeModifier.Operation operation
    ) {
        AttributeInstance instance = entity.getAttribute(attribute);

        if (instance == null) {
            return;
        }

        instance.addOrUpdateTransientModifier(new AttributeModifier(id, amount, operation));
    }
}
