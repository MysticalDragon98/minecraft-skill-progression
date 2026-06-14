package net.local.skill_progression;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public final class PlayerProgressionApplier {
    private static final Identifier PLAYER_HEALTH_ID = Identifier.fromNamespaceAndPath(SkillProgressionMod.MOD_ID, "player_health");
    private static final Identifier PLAYER_SPEED_ID = Identifier.fromNamespaceAndPath(SkillProgressionMod.MOD_ID, "player_speed");
    private static final Identifier PLAYER_KNOCKBACK_RESISTANCE_ID = Identifier.fromNamespaceAndPath(SkillProgressionMod.MOD_ID, "player_knockback_resistance");
    private static final Identifier PLAYER_LUCK_ID = Identifier.fromNamespaceAndPath(SkillProgressionMod.MOD_ID, "player_luck");
    private static final Identifier PLAYER_FALL_DAMAGE_ID = Identifier.fromNamespaceAndPath(SkillProgressionMod.MOD_ID, "player_fall_damage");
    private static final Identifier WEAPON_ATTACK_SPEED_ID = Identifier.fromNamespaceAndPath(SkillProgressionMod.MOD_ID, "weapon_attack_speed");
    private static final Identifier WEAPON_RANGE_ID = Identifier.fromNamespaceAndPath(SkillProgressionMod.MOD_ID, "weapon_range");
    private static final int SURVIVOR_COOLDOWN_TICKS = 90 * 20;
    private static final int LAST_CHANCE_COOLDOWN_TICKS = 10 * 60 * 20;
    private static final int WEAPON_SWAP_BONUS_WINDOW_TICKS = 40;
    private static final int WEAPON_SWAP_COOLDOWN_TICKS = 8 * 20;
    private static final Map<UUID, SkillType> LAST_WEAPON_SKILL = new HashMap<>();
    private static final Map<UUID, Long> LAST_WEAPON_SWAP_TICK = new HashMap<>();
    private static final Map<UUID, Long> WEAPON_SWAP_BONUS_COOLDOWN = new HashMap<>();

    private PlayerProgressionApplier() {
    }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                tickPlayer(player);
            }
        });
        ServerLivingEntityEvents.ALLOW_DEATH.register(PlayerProgressionApplier::allowDeath);
    }

    public static void tickPlayer(ServerPlayer player) {
        int playerLevel = SkillProgressionState.level(player, SkillType.PLAYER_LEVEL);
        applyMultiplier(player, Attributes.MAX_HEALTH, PLAYER_HEALTH_ID, PlayerProgressionRules.maxHealthMultiplier(playerLevel) - 1.0D);
        applyMultiplier(player, Attributes.MOVEMENT_SPEED, PLAYER_SPEED_ID, PlayerProgressionRules.speedMultiplier(playerLevel) - 1.0D);
        applyValue(player, Attributes.KNOCKBACK_RESISTANCE, PLAYER_KNOCKBACK_RESISTANCE_ID, PlayerProgressionRules.knockbackResistance(playerLevel));
        applyValue(player, Attributes.LUCK, PLAYER_LUCK_ID, PlayerProgressionRules.lootBonus(playerLevel));
        applyMultiplier(player, Attributes.FALL_DAMAGE_MULTIPLIER, PLAYER_FALL_DAMAGE_ID, playerLevel >= 10 ? -0.08D : 0.0D);
        applyHeldWeaponModifiers(player);
        trackWeaponSwap(player);

        long gameTime = player.level().getGameTime();
        if (gameTime % 100 == 0) {
            awardExplorationExperience(player);
        }

        if (playerLevel >= 20
                && player.getHealth() <= player.getMaxHealth() * 0.25F
                && gameTime >= SkillProgressionState.survivorCooldownUntil(player)) {
            player.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 3 * 20, 0));
            SkillProgressionState.setSurvivorCooldownUntil(player, gameTime + SURVIVOR_COOLDOWN_TICKS);
        }

        if (gameTime % 80 == 0 && player.getHealth() < player.getMaxHealth() && player.getFoodData().hasEnoughFood()) {
            float healAmount = (float) Math.max(0.0D, 0.25D * (PlayerProgressionRules.regenerationMultiplier(playerLevel) - 1.0D));
            if (healAmount > 0.0F) {
                player.heal(healAmount);
            }
        }
    }

    public static boolean consumeWeaponSwapBonus(Player player) {
        int playerLevel = SkillProgressionState.level(player, SkillType.PLAYER_LEVEL);

        if (playerLevel < 15) {
            return false;
        }

        long gameTime = player.level().getGameTime();
        UUID uuid = player.getUUID();
        long swappedAt = LAST_WEAPON_SWAP_TICK.getOrDefault(uuid, Long.MIN_VALUE);
        long cooldownUntil = WEAPON_SWAP_BONUS_COOLDOWN.getOrDefault(uuid, 0L);

        if (gameTime - swappedAt <= WEAPON_SWAP_BONUS_WINDOW_TICKS && gameTime >= cooldownUntil) {
            WEAPON_SWAP_BONUS_COOLDOWN.put(uuid, gameTime + WEAPON_SWAP_COOLDOWN_TICKS);
            return true;
        }

        return false;
    }

    public static void clearTransientState(UUID uuid) {
        LAST_WEAPON_SKILL.remove(uuid);
        LAST_WEAPON_SWAP_TICK.remove(uuid);
        WEAPON_SWAP_BONUS_COOLDOWN.remove(uuid);
    }

    public static void clearTransientState() {
        LAST_WEAPON_SKILL.clear();
        LAST_WEAPON_SWAP_TICK.clear();
        WEAPON_SWAP_BONUS_COOLDOWN.clear();
    }

    public static double adjustedIncomingDamageBeforeArmor(Player player, DamageSource source, double amount) {
        int playerLevel = SkillProgressionState.level(player, SkillType.PLAYER_LEVEL);
        double adjusted = amount;

        if (playerLevel >= 10 && source.is(DamageTypes.FALL)) {
            adjusted *= 0.92D;
        }

        return adjusted;
    }

    public static double adjustedIncomingDamageAfterArmor(Player player, double amount) {
        int playerLevel = SkillProgressionState.level(player, SkillType.PLAYER_LEVEL);

        return amount * Math.max(0.0D, 1.0D - PlayerProgressionRules.naturalDefense(playerLevel));
    }

    private static boolean allowDeath(LivingEntity entity, DamageSource source, float damageAmount) {
        if (!(entity instanceof ServerPlayer player)) {
            return true;
        }

        int playerLevel = SkillProgressionState.level(player, SkillType.PLAYER_LEVEL);
        long gameTime = player.level().getGameTime();

        if (playerLevel < 50
                || gameTime < SkillProgressionState.lastChanceCooldownUntil(player)
                || source.is(DamageTypes.FELL_OUT_OF_WORLD)
                || source.is(DamageTypes.GENERIC_KILL)
                || damageAmount > player.getMaxHealth() * 2.5F) {
            return true;
        }

        player.setHealth(1.0F);
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 6 * 20, 1));
        SkillProgressionState.setLastChanceCooldownUntil(player, gameTime + LAST_CHANCE_COOLDOWN_TICKS);
        return false;
    }

    private static void applyHeldWeaponModifiers(Player player) {
        SkillType skill = CombatProgressionRules.matchingSkill(player.getMainHandItem());

        if (skill == null) {
            removeModifier(player, Attributes.ATTACK_SPEED, WEAPON_ATTACK_SPEED_ID);
            removeModifier(player, Attributes.ENTITY_INTERACTION_RANGE, WEAPON_RANGE_ID);
            return;
        }

        removeModifier(player, Attributes.ENTITY_INTERACTION_RANGE, WEAPON_RANGE_ID);

        if (!CombatProgressionRules.isRanged(skill)) {
            applyMultiplier(player, Attributes.ATTACK_SPEED, WEAPON_ATTACK_SPEED_ID, CombatProgressionRules.attackSpeedMultiplier(player, skill) - 1.0D);
        } else {
            removeModifier(player, Attributes.ATTACK_SPEED, WEAPON_ATTACK_SPEED_ID);
        }
    }

    private static void trackWeaponSwap(Player player) {
        UUID uuid = player.getUUID();
        SkillType skill = CombatProgressionRules.matchingSkill(player.getMainHandItem());
        SkillType previous = LAST_WEAPON_SKILL.put(uuid, skill);

        if (previous != skill) {
            LAST_WEAPON_SWAP_TICK.put(uuid, player.level().getGameTime());
        }
    }

    private static void awardExplorationExperience(ServerPlayer player) {
        int regionX = player.blockPosition().getX() >> 9;
        int regionZ = player.blockPosition().getZ() >> 9;
        int regionKey = Objects.hash(player.level().dimension().identifier().toString(), regionX, regionZ);

        if (SkillProgressionState.markVisitedRegion(player, regionKey)) {
            double distance = Math.sqrt(player.getX() * player.getX() + player.getZ() * player.getZ());
            double experience = 50.0D * (1.0D + Math.min(3.0D, distance / 500.0D));
            SkillProgressionState.addExperience(player, SkillType.PLAYER_LEVEL, experience);
        }
    }

    private static void applyMultiplier(Player player, Holder<Attribute> attribute, Identifier id, double amount) {
        applyModifier(player, attribute, id, amount, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    }

    private static void applyValue(Player player, Holder<Attribute> attribute, Identifier id, double amount) {
        applyModifier(player, attribute, id, amount, AttributeModifier.Operation.ADD_VALUE);
    }

    private static void applyModifier(
            Player player,
            Holder<Attribute> attribute,
            Identifier id,
            double amount,
            AttributeModifier.Operation operation
    ) {
        AttributeInstance instance = player.getAttribute(attribute);

        if (instance == null) {
            return;
        }

        instance.addOrUpdateTransientModifier(new AttributeModifier(id, amount, operation));
    }

    private static void removeModifier(Player player, Holder<Attribute> attribute, Identifier id) {
        AttributeInstance instance = player.getAttribute(attribute);

        if (instance != null) {
            instance.removeModifier(id);
        }
    }
}
