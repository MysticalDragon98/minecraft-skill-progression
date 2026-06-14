package net.local.skill_progression.mixin;

import net.local.skill_progression.CombatProgressionRules;
import net.local.skill_progression.SkillType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BowItem.class)
public abstract class BowItemMixin {
    @Unique
    private static final ThreadLocal<Float> skillProgression$rangeMultiplier = ThreadLocal.withInitial(() -> 1.0F);

    @Inject(method = "releaseUsing", at = @At("HEAD"))
    private void skillProgression$captureBowRange(ItemStack stack, Level level, LivingEntity user, int timeLeft, CallbackInfoReturnable<Boolean> cir) {
        if (user instanceof Player player) {
            skillProgression$rangeMultiplier.set((float) CombatProgressionRules.rangeMultiplier(player, SkillType.BOW_COMBAT));
        }
    }

    @ModifyArg(
            method = "releaseUsing",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/BowItem;shoot(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/item/ItemStack;Ljava/util/List;FFZLnet/minecraft/world/entity/LivingEntity;)V"
            ),
            index = 5
    )
    private float skillProgression$applyBowRange(float power) {
        return power * skillProgression$rangeMultiplier.get();
    }

    @Inject(method = "releaseUsing", at = @At("RETURN"))
    private void skillProgression$clearBowRange(ItemStack stack, Level level, LivingEntity user, int timeLeft, CallbackInfoReturnable<Boolean> cir) {
        skillProgression$rangeMultiplier.remove();
    }
}
