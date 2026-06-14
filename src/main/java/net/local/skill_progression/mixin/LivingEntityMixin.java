package net.local.skill_progression.mixin;

import net.local.skill_progression.CombatProgressionRules;
import net.local.skill_progression.MobProgressionRules;
import net.local.skill_progression.PlayerProgressionRules;
import net.local.skill_progression.SkillProgressionState;
import net.local.skill_progression.SkillType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    private static final double BASE_MOB_KILL_EXPERIENCE = 10.0D;

    @ModifyVariable(method = "hurtServer", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float skillProgression$applyPlayerDamageScaling(float amount, ServerLevel level, DamageSource source) {
        Entity attacker = source.getEntity();

        if (!(attacker instanceof Player player)) {
            return amount;
        }

        SkillType weaponSkill = CombatProgressionRules.matchingSkill(weaponStack(source, player));
        if (weaponSkill == null) {
            return amount;
        }

        int playerLevel = SkillProgressionState.level(player, SkillType.PLAYER_LEVEL);
        double playerMultiplier = CombatProgressionRules.isRanged(weaponSkill)
                ? PlayerProgressionRules.rangedDamageMultiplier(playerLevel)
                : PlayerProgressionRules.meleeDamageMultiplier(playerLevel);
        double weaponMultiplier = CombatProgressionRules.damageMultiplier(player, weaponSkill);

        return (float) (amount * playerMultiplier * weaponMultiplier);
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
        SkillProgressionState.addExperience(player, SkillType.PLAYER_LEVEL, experience);
    }

    private static ItemStack weaponStack(DamageSource source, Player player) {
        ItemStack weapon = source.getWeaponItem();

        if (weapon != null && !weapon.isEmpty()) {
            return weapon;
        }

        return player.getMainHandItem();
    }
}
