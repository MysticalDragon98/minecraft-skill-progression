package net.local.skill_progression.mixin;

import net.local.skill_progression.SkillMiningRules;
import net.local.skill_progression.SkillProgressionState;
import net.local.skill_progression.SkillType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class PlayerMixin {
    @Inject(method = "getDestroySpeed", at = @At("RETURN"), cancellable = true)
    private void skillProgression$applyMiningSpeed(BlockState state, CallbackInfoReturnable<Float> cir) {
        Player player = (Player) (Object) this;
        float originalSpeed = cir.getReturnValueF();

        if (originalSpeed <= 0.0F) {
            return;
        }

        SkillType skill = SkillMiningRules.matchingSkill(player, state);

        if (skill == null) {
            return;
        }

        cir.setReturnValue((float) (originalSpeed * SkillMiningRules.miningSpeedMultiplier(player, skill)));
    }

    @ModifyVariable(method = "causeFoodExhaustion", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float skillProgression$applyHungerReduction(float exhaustion) {
        Player player = (Player) (Object) this;

        if (SkillProgressionState.level(player, SkillType.PLAYER_LEVEL) >= 10) {
            return exhaustion * 0.95F;
        }

        return exhaustion;
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void skillProgression$loadProgression(ValueInput input, CallbackInfo ci) {
        SkillProgressionState.load((Player) (Object) this, input);
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void skillProgression$saveProgression(ValueOutput output, CallbackInfo ci) {
        SkillProgressionState.save((Player) (Object) this, output);
    }
}
