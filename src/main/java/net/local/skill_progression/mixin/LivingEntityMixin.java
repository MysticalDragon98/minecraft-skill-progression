package net.local.skill_progression.mixin;

import net.local.skill_progression.CombatProgressionRules;
import net.local.skill_progression.MobProgressionRules;
import net.local.skill_progression.MobScalingProfile;
import net.local.skill_progression.PlayerProgressionApplier;
import net.local.skill_progression.PlayerProgressionRules;
import net.local.skill_progression.SkillProgressionState;
import net.local.skill_progression.SkillType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.effect.MobEffectInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    private static final double BASE_MOB_KILL_EXPERIENCE = 10.0D;

    @ModifyVariable(method = "hurtServer", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float skillProgression$applyPlayerDamageScaling(float amount, ServerLevel level, DamageSource source) {
        LivingEntity target = (LivingEntity) (Object) this;
        Entity attacker = source.getEntity();

        if (target instanceof Player playerTarget) {
            amount = (float) PlayerProgressionApplier.adjustedIncomingDamageBeforeArmor(playerTarget, source, amount);
        }

        if (attacker instanceof LivingEntity mobAttacker && !(mobAttacker instanceof Player)) {
            amount = (float) (amount * MobScalingProfile.profileFor(mobAttacker)
                    .map(profile -> MobProgressionRules.attackMultiplier(profile, MobProgressionRules.levelFor(mobAttacker)))
                    .orElse(1.0D));
            return amount;
        }

        if (!(attacker instanceof Player player)) {
            return amount;
        }

        ItemStack weapon = weaponStack(source, player);
        SkillType weaponSkill = CombatProgressionRules.matchingSkill(weapon);
        if (weaponSkill == null) {
            return amount;
        }

        if (weaponSkill == SkillType.HOE_COMBAT && player.getCooldowns().isOnCooldown(weapon)) {
            return 0.0F;
        }

        if (source.getDirectEntity() instanceof AbstractArrow && !(source.getDirectEntity() instanceof ThrownTrident)) {
            double rangeMultiplier = CombatProgressionRules.rangeMultiplier(player, weaponSkill);
            if (rangeMultiplier > 0.0D) {
                amount = (float) (amount / rangeMultiplier);
            }
        }

        int playerLevel = SkillProgressionState.level(player, SkillType.PLAYER_LEVEL);
        double playerMultiplier = CombatProgressionRules.isRanged(weaponSkill)
                ? PlayerProgressionRules.rangedDamageMultiplier(playerLevel)
                : PlayerProgressionRules.meleeDamageMultiplier(playerLevel);
        double weaponMultiplier = CombatProgressionRules.damageMultiplier(player, weaponSkill);
        double hunterMultiplier = 1.0D + MobScalingProfile.profileFor(target)
                .map(profile -> PlayerProgressionRules.hunterDamageBonus(playerLevel, MobProgressionRules.levelFor(target), profile.isBoss()))
                .orElse(0.0D);

        if (PlayerProgressionApplier.consumeWeaponSwapBonus(player)) {
            hunterMultiplier *= 1.08D;
        }

        applyWeaponSideEffects(player, target, weaponSkill, weapon);

        return (float) (amount * playerMultiplier * weaponMultiplier * hunterMultiplier);
    }

    @Inject(method = "getDamageAfterArmorAbsorb", at = @At("RETURN"), cancellable = true)
    private void skillProgression$applyNaturalDefenseAfterArmor(DamageSource source, float amount, CallbackInfoReturnable<Float> cir) {
        LivingEntity target = (LivingEntity) (Object) this;

        if (target instanceof Player playerTarget) {
            cir.setReturnValue((float) PlayerProgressionApplier.adjustedIncomingDamageAfterArmor(playerTarget, cir.getReturnValueF()));
        }
    }

    @ModifyVariable(method = "addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private MobEffectInstance skillProgression$reduceNegativeEffectDuration(MobEffectInstance effect) {
        LivingEntity target = (LivingEntity) (Object) this;

        if (!(target instanceof Player player)) {
            return effect;
        }

        float multiplier = PlayerProgressionRules.negativeEffectDurationMultiplier(
                SkillProgressionState.level(player, SkillType.PLAYER_LEVEL),
                effect.is(net.minecraft.world.effect.MobEffects.POISON),
                effect.is(net.minecraft.world.effect.MobEffects.WITHER),
                effect.is(net.minecraft.world.effect.MobEffects.SLOWNESS),
                effect.is(net.minecraft.world.effect.MobEffects.WEAKNESS),
                effect.is(net.minecraft.world.effect.MobEffects.DARKNESS)
        );

        return multiplier >= 1.0F ? effect : effect.withScaledDuration(multiplier);
    }

    @Inject(method = "die", at = @At("TAIL"))
    private void skillProgression$awardCombatProgression(DamageSource source, CallbackInfo ci) {
        LivingEntity killed = (LivingEntity) (Object) this;
        Entity attacker = source.getEntity();

        if (!(attacker instanceof Player player) || killed instanceof Player) {
            return;
        }

        SkillType weaponSkill = CombatProgressionRules.matchingSkill(weaponStack(source, player));
        int mobLevel = MobProgressionRules.levelFor(killed);

        if (weaponSkill != null) {
            SkillProgressionState.addLevels(player, weaponSkill, mobLevel);
        }

        int playerLevel = SkillProgressionState.level(player, SkillType.PLAYER_LEVEL);
        double experience = PlayerProgressionRules.mobKillExperience(
                playerLevel,
                mobLevel,
                BASE_MOB_KILL_EXPERIENCE * mobLevel
        );
        experience *= 1.0D + PlayerProgressionRules.lootBonus(playerLevel);

        if (MobScalingProfile.profileFor(killed).map(MobScalingProfile::isBoss).orElse(false)) {
            experience *= 3.0D;
        }

        SkillProgressionState.addExperience(player, SkillType.PLAYER_LEVEL, experience);
    }

    private static void applyWeaponSideEffects(Player player, LivingEntity target, SkillType weaponSkill, ItemStack stack) {
        if (weaponSkill == SkillType.HOE_COMBAT) {
            double knockback = CombatProgressionRules.knockbackBonus(player, weaponSkill);
            if (knockback > 0.0D) {
                target.knockback(knockback, player.getX() - target.getX(), player.getZ() - target.getZ());
            }

            int cooldownTicks = (int) Math.round(10.0D * CombatProgressionRules.reloadMultiplier(player, weaponSkill));
            player.getCooldowns().addCooldown(stack, Math.max(2, cooldownTicks));
        }

        if (weaponSkill == SkillType.PICKAXE_COMBAT) {
            int cooldownTicks = (int) Math.round(20.0D * CombatProgressionRules.pickaxeAttackCooldownSeconds(player));
            if (cooldownTicks > 0) {
                player.getCooldowns().addCooldown(stack, cooldownTicks);
            }
        }
    }

    private static ItemStack weaponStack(DamageSource source, Player player) {
        ItemStack weapon = source.getWeaponItem();

        if (weapon != null && !weapon.isEmpty()) {
            return weapon;
        }

        return player.getMainHandItem();
    }
}
