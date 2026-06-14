package net.local.skill_progression;

import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class CombatProgressionRules {
    private CombatProgressionRules() {
    }

    public static SkillType matchingSkill(ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }

        if (stack.typeHolder().is(ItemTags.SWORDS)) {
            return SkillType.SWORD_COMBAT;
        }

        if (stack.typeHolder().is(ItemTags.AXES)) {
            return SkillType.AXE_COMBAT;
        }

        if (stack.is(Items.BOW)) {
            return SkillType.BOW_COMBAT;
        }

        if (stack.typeHolder().is(ItemTags.HOES)) {
            return SkillType.HOE_COMBAT;
        }

        if (stack.typeHolder().is(ItemTags.PICKAXES)) {
            return SkillType.PICKAXE_COMBAT;
        }

        if (stack.is(Items.MACE)) {
            return SkillType.MACE_COMBAT;
        }

        if (stack.is(Items.TRIDENT)) {
            return SkillType.TRIDENT_COMBAT;
        }

        if (stack.is(Items.CROSSBOW)) {
            return SkillType.CROSSBOW_COMBAT;
        }

        return null;
    }

    public static boolean isRanged(SkillType skill) {
        return skill == SkillType.BOW_COMBAT
                || skill == SkillType.TRIDENT_COMBAT
                || skill == SkillType.CROSSBOW_COMBAT;
    }

    public static double damageMultiplier(Player player, SkillType skill) {
        int level = SkillProgressionState.level(player, skill);

        return switch (skill) {
            case SWORD_COMBAT -> 0.2D + 0.1D * level;
            case AXE_COMBAT -> 0.2D + 0.2D * level;
            case BOW_COMBAT -> 0.2D + 0.1D * level;
            case HOE_COMBAT -> 0.2D + 0.15D * level;
            case PICKAXE_COMBAT -> 0.2D + 0.2D * level;
            case MACE_COMBAT -> 0.2D + 0.25D * level;
            case TRIDENT_COMBAT -> 0.2D + 0.2D * level;
            case CROSSBOW_COMBAT -> 0.2D + 0.1D * level;
            default -> 1.0D;
        };
    }

    public static double attackSpeedMultiplier(Player player, SkillType skill) {
        int level = SkillProgressionState.level(player, skill);

        return switch (skill) {
            case SWORD_COMBAT -> 0.5D + 0.2D * level;
            case AXE_COMBAT -> 0.5D + 0.1D * level;
            case HOE_COMBAT -> 0.5D + 0.15D * level;
            case PICKAXE_COMBAT -> 0.5D + 0.1D * level;
            case MACE_COMBAT -> 0.5D + 0.05D * level;
            default -> 1.0D;
        };
    }

    public static double rangeMultiplier(Player player, SkillType skill) {
        int level = SkillProgressionState.level(player, skill);

        return switch (skill) {
            case BOW_COMBAT -> 0.5D + 0.2D * level;
            case TRIDENT_COMBAT -> 0.5D + 0.1D * level;
            case CROSSBOW_COMBAT -> 0.5D + 0.15D * level;
            default -> 1.0D;
        };
    }

    public static double reloadMultiplier(Player player, SkillType skill) {
        int level = SkillProgressionState.level(player, skill);

        return switch (skill) {
            case HOE_COMBAT -> Math.max(0.1D, 2.0D - 0.05D * level);
            case CROSSBOW_COMBAT -> Math.max(0.1D, 2.0D - 0.1D * level);
            default -> 1.0D;
        };
    }

    public static double knockbackBonus(Player player, SkillType skill) {
        if (skill != SkillType.HOE_COMBAT) {
            return 0.0D;
        }

        return 0.1D * SkillProgressionState.level(player, skill);
    }

    public static double pickaxeAttackCooldownSeconds(Player player) {
        return 0.05D * SkillProgressionState.level(player, SkillType.PICKAXE_COMBAT);
    }
}
