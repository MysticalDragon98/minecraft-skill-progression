package net.local.skill_progression;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class SkillProgressionState {
    private static final String SAVE_KEY = "SkillProgression";
    private static final String LEVEL_KEY = "Level";
    private static final String EXPERIENCE_KEY = "Experience";
    private static final double BASE_EXPERIENCE = 10.0D;
    private static final double EXPERIENCE_FACTOR = 1.21D;
    private static final Map<UUID, EnumMap<SkillType, SkillProgress>> PLAYER_SKILLS = new HashMap<>();

    private SkillProgressionState() {
    }

    public static synchronized Iterable<SkillProgress> skills(Player player) {
        List<SkillProgress> skills = new ArrayList<>();

        for (SkillProgress progress : playerSkills(player).values()) {
            skills.add(progress.copy());
        }

        return skills;
    }

    public static synchronized int level(Player player, SkillType skill) {
        return playerSkills(player).get(skill).level();
    }

    public static synchronized void addExperience(Player player, SkillType skill, double amount) {
        if (amount <= 0.0D) {
            return;
        }

        playerSkills(player).get(skill).addExperience(amount);
    }

    public static synchronized void addLevels(Player player, SkillType skill, int levels) {
        if (levels <= 0) {
            return;
        }

        playerSkills(player).get(skill).addLevels(levels);
    }

    public static synchronized void load(Player player, ValueInput input) {
        EnumMap<SkillType, SkillProgress> skills = createSkills();
        ValueInput progressionInput = input.childOrEmpty(SAVE_KEY);

        for (SkillType skill : SkillType.values()) {
            skills.get(skill).load(progressionInput.childOrEmpty(skill.name()));
        }

        PLAYER_SKILLS.put(player.getUUID(), skills);
    }

    public static synchronized void save(Player player, ValueOutput output) {
        ValueOutput progressionOutput = output.child(SAVE_KEY);

        for (SkillProgress progress : playerSkills(player).values()) {
            progress.save(progressionOutput.child(progress.type().name()));
        }
    }

    private static EnumMap<SkillType, SkillProgress> playerSkills(Player player) {
        return PLAYER_SKILLS.computeIfAbsent(player.getUUID(), uuid -> createSkills());
    }

    private static EnumMap<SkillType, SkillProgress> createSkills() {
        EnumMap<SkillType, SkillProgress> skills = new EnumMap<>(SkillType.class);

        for (SkillType skill : SkillType.values()) {
            skills.put(skill, new SkillProgress(skill));
        }

        return skills;
    }

    public static final class SkillProgress {
        private final SkillType type;
        private int level;
        private double experience;

        private SkillProgress(SkillType type) {
            this.type = type;
            this.level = initialLevel(type);
        }

        public SkillType type() {
            return type;
        }

        public int level() {
            return level;
        }

        public double experience() {
            return experience;
        }

        public double experienceToNextLevel() {
            if (type == SkillType.PLAYER_LEVEL) {
                return PlayerProgressionRules.requiredExperienceForNextLevel(level);
            }

            return BASE_EXPERIENCE * Math.pow(EXPERIENCE_FACTOR, level);
        }

        public double progress() {
            return Math.min(1.0D, experience / experienceToNextLevel());
        }

        private void addExperience(double amount) {
            experience += amount;

            while (experience >= experienceToNextLevel()) {
                experience -= experienceToNextLevel();
                level++;
            }
        }

        private void addLevels(int levels) {
            level += levels;
        }

        private void load(ValueInput input) {
            level = Math.max(initialLevel(type), input.getIntOr(LEVEL_KEY, initialLevel(type)));
            experience = Math.max(0.0D, input.getDoubleOr(EXPERIENCE_KEY, 0.0D));

            while (experience >= experienceToNextLevel()) {
                experience -= experienceToNextLevel();
                level++;
            }
        }

        private void save(ValueOutput output) {
            output.putInt(LEVEL_KEY, level);
            output.putDouble(EXPERIENCE_KEY, experience);
        }

        private SkillProgress copy() {
            SkillProgress copy = new SkillProgress(type);
            copy.level = level;
            copy.experience = experience;
            return copy;
        }

        private static int initialLevel(SkillType type) {
            return type == SkillType.PLAYER_LEVEL ? 1 : 0;
        }
    }
}
