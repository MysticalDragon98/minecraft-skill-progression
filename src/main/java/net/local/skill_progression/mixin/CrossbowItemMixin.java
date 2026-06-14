package net.local.skill_progression.mixin;

import net.local.skill_progression.CombatProgressionRules;
import net.local.skill_progression.SkillType;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CrossbowItem.class)
public abstract class CrossbowItemMixin {
    @Unique
    private static final ThreadLocal<Float> skillProgression$rangeMultiplier = ThreadLocal.withInitial(() -> 1.0F);

    @Inject(method = "getChargeDuration", at = @At("RETURN"), cancellable = true)
    private static void skillProgression$applyCrossbowReload(ItemStack stack, LivingEntity user, CallbackInfoReturnable<Integer> cir) {
        if (user instanceof Player player) {
            int adjusted = (int) Math.round(cir.getReturnValueI() * CombatProgressionRules.reloadMultiplier(player, SkillType.CROSSBOW_COMBAT));
            cir.setReturnValue(Math.max(1, adjusted));
        }
    }

    @Inject(method = "performShooting", at = @At("HEAD"))
    private void skillProgression$captureCrossbowRange(Level level, LivingEntity shooter, InteractionHand hand, ItemStack stack, float power, float uncertainty, LivingEntity target, CallbackInfo ci) {
        if (shooter instanceof Player player) {
            skillProgression$rangeMultiplier.set((float) CombatProgressionRules.rangeMultiplier(player, SkillType.CROSSBOW_COMBAT));
        }
    }

    @ModifyArg(
            method = "performShooting",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/CrossbowItem;shoot(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/item/ItemStack;Ljava/util/List;FFZLnet/minecraft/world/entity/LivingEntity;)V"
            ),
            index = 5
    )
    private float skillProgression$applyCrossbowRange(float power) {
        return power * skillProgression$rangeMultiplier.get();
    }

    @Inject(method = "performShooting", at = @At("RETURN"))
    private void skillProgression$clearCrossbowRange(Level level, LivingEntity shooter, InteractionHand hand, ItemStack stack, float power, float uncertainty, LivingEntity target, CallbackInfo ci) {
        skillProgression$rangeMultiplier.remove();
    }
}
