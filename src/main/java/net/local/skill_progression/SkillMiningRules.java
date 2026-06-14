package net.local.skill_progression;

import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public final class SkillMiningRules {
    public static final double EXPERIENCE_PER_BLOCK = 1.0D;
    private static final double INITIAL_MINING_SPEED_MULTIPLIER = 0.2D;
    private static final double MINING_SPEED_MULTIPLIER_PER_LEVEL = 0.1D;

    private SkillMiningRules() {
    }

    public static SkillType matchingSkill(Player player, BlockState state) {
        if (player.isCreative() || player.isSpectator() || state.isAir()) {
            return null;
        }

        ItemStack stack = player.getMainHandItem();

        if (stack.isEmpty()) {
            return SkillType.HAND_MINING;
        }

        if (isTool(stack, ItemTags.SHOVELS) && isMineableWith(state, BlockTags.MINEABLE_WITH_SHOVEL)) {
            return SkillType.SHOVEL_DIGGING;
        }

        if (isTool(stack, ItemTags.AXES) && isMineableWith(state, BlockTags.MINEABLE_WITH_AXE)) {
            return SkillType.AXE_CHOPPING;
        }

        if (isTool(stack, ItemTags.PICKAXES) && isMineableWith(state, BlockTags.MINEABLE_WITH_PICKAXE)) {
            return SkillType.PICKAXE_MINING;
        }

        if (isSupportedMiningTool(stack)) {
            return null;
        }

        return SkillType.HAND_MINING;
    }

    public static double miningSpeedMultiplier(Player player, SkillType skill) {
        return INITIAL_MINING_SPEED_MULTIPLIER
                + SkillProgressionState.level(player, skill) * MINING_SPEED_MULTIPLIER_PER_LEVEL;
    }

    private static boolean isTool(ItemStack stack, TagKey<Item> tag) {
        return stack.typeHolder().is(tag);
    }

    private static boolean isSupportedMiningTool(ItemStack stack) {
        return isTool(stack, ItemTags.SHOVELS)
                || isTool(stack, ItemTags.AXES)
                || isTool(stack, ItemTags.PICKAXES);
    }

    private static boolean isMineableWith(BlockState state, TagKey<Block> tag) {
        return state.is(tag, ignored -> true);
    }
}
