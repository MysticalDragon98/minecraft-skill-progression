package net.local.skill_progression.mixin;

import net.local.skill_progression.CombatProgressionRules;
import net.local.skill_progression.SkillType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CrossbowItem.class)
public abstract class CrossbowItemMixin {
    @Inject(method = "getChargeDuration", at = @At("RETURN"), cancellable = true)
    private static void skillProgression$applyCrossbowReload(ItemStack stack, LivingEntity user, CallbackInfoReturnable<Integer> cir) {
        if (user instanceof Player player) {
            int adjusted = (int) Math.round(cir.getReturnValueI() * CombatProgressionRules.reloadMultiplier(player, SkillType.CROSSBOW_COMBAT));
            cir.setReturnValue(Math.max(1, adjusted));
        }
    }
}
