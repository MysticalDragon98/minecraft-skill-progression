package net.local.skill_progression;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class SkillProgressionState {
    private static final String SAVE_KEY = "SkillProgression";
    private static final String SKILLS_KEY = "Skills";
    private static final String VISITED_REGIONS_KEY = "VisitedRegions";
    private static final String SURVIVOR_COOLDOWN_KEY = "SurvivorCooldown";
    private static final String LAST_CHANCE_COOLDOWN_KEY = "LastChanceCooldown";
    private static final String LEVEL_KEY = "Level";
    private static final String EXPERIENCE_KEY = "Experience";
    private static final double BASE_EXPERIENCE = 10.0D;
    private static final double GENERAL_EXPERIENCE_FACTOR = 1.2D;
    private static final double MINING_EXPERIENCE_FACTOR = 1.21D;
    private static final Map<UUID, PlayerProgressionData> PLAYER_DATA = new HashMap<>();
    private static final EnumMap<SkillType, SkillProgress> CLIENT_SKILLS = createSkills();

    private SkillProgressionState() {
    }

    public static synchronized Iterable<SkillProgress> skills(Player player) {
        List<SkillProgress> skills = new ArrayList<>();
        EnumMap<SkillType, SkillProgress> source = player.level().isClientSide()
                ? CLIENT_SKILLS
                : playerData(player).skills();

        for (SkillProgress progress : source.values()) {
            skills.add(progress.copy());
        }

        return skills;
    }

    public static synchronized List<SkillProgress> skillSnapshot(Player player) {
        List<SkillProgress> skills = new ArrayList<>();

        for (SkillProgress progress : playerData(player).skills().values()) {
            skills.add(progress.copy());
        }

        return skills;
    }

    public static synchronized void applyClientSnapshot(List<SkillProgress> skills) {
        for (SkillProgress progress : skills) {
            CLIENT_SKILLS.put(progress.type(), progress.copy());
        }
    }

    public static synchronized void resetClientSnapshot() {
        CLIENT_SKILLS.clear();
        CLIENT_SKILLS.putAll(createSkills());
    }

    public static synchronized void forget(UUID uuid) {
        PLAYER_DATA.remove(uuid);
    }

    public static synchronized void clearServerData() {
        PLAYER_DATA.clear();
    }

    public static synchronized int level(Player player, SkillType skill) {
        if (player.level().isClientSide()) {
            return CLIENT_SKILLS.get(skill).level();
        }

        return playerData(player).skills().get(skill).level();
    }

    public static synchronized void addExperience(Player player, SkillType skill, double amount) {
        if (amount <= 0.0D) {
            return;
        }

        playerData(player).skills().get(skill).addExperience(amount);
        SkillProgressionNetworking.sync(player);
    }

    public static synchronized void addLevels(Player player, SkillType skill, int levels) {
        if (levels <= 0) {
            return;
        }

        playerData(player).skills().get(skill).addLevels(levels);
        SkillProgressionNetworking.sync(player);
    }

    public static synchronized boolean markVisitedRegion(Player player, int regionKey) {
        boolean added = playerData(player).visitedRegions().add(regionKey);

        if (added) {
            SkillProgressionNetworking.sync(player);
        }

        return added;
    }

    public static synchronized long survivorCooldownUntil(Player player) {
        return playerData(player).survivorCooldownUntil();
    }

    public static synchronized void setSurvivorCooldownUntil(Player player, long gameTime) {
        playerData(player).setSurvivorCooldownUntil(gameTime);
    }

    public static synchronized long lastChanceCooldownUntil(Player player) {
        return playerData(player).lastChanceCooldownUntil();
    }

    public static synchronized void setLastChanceCooldownUntil(Player player, long gameTime) {
        playerData(player).setLastChanceCooldownUntil(gameTime);
    }

    public static synchronized void load(Player player, ValueInput input) {
        ValueInput progressionInput = input.childOrEmpty(SAVE_KEY);
        ValueInput skillsInput = progressionInput.childOrEmpty(SKILLS_KEY);
        PlayerProgressionData data = new PlayerProgressionData();

        for (SkillType skill : SkillType.values()) {
            data.skills().get(skill).load(skillsInput.childOrEmpty(skill.name()));
        }

        for (int region : progressionInput.getIntArray(VISITED_REGIONS_KEY).orElse(new int[0])) {
            data.visitedRegions().add(region);
        }

        data.setSurvivorCooldownUntil(progressionInput.getLongOr(SURVIVOR_COOLDOWN_KEY, 0L));
        data.setLastChanceCooldownUntil(progressionInput.getLongOr(LAST_CHANCE_COOLDOWN_KEY, 0L));
        PLAYER_DATA.put(player.getUUID(), data);
    }

    public static synchronized void save(Player player, ValueOutput output) {
        ValueOutput progressionOutput = output.child(SAVE_KEY);
        ValueOutput skillsOutput = progressionOutput.child(SKILLS_KEY);
        PlayerProgressionData data = playerData(player);

        for (SkillProgress progress : data.skills().values()) {
            progress.save(skillsOutput.child(progress.type().name()));
        }

        progressionOutput.putIntArray(
                VISITED_REGIONS_KEY,
                data.visitedRegions().stream().mapToInt(Integer::intValue).toArray()
        );
        progressionOutput.putLong(SURVIVOR_COOLDOWN_KEY, data.survivorCooldownUntil());
        progressionOutput.putLong(LAST_CHANCE_COOLDOWN_KEY, data.lastChanceCooldownUntil());
    }

    private static PlayerProgressionData playerData(Player player) {
        return PLAYER_DATA.computeIfAbsent(player.getUUID(), uuid -> new PlayerProgressionData());
    }

    private static EnumMap<SkillType, SkillProgress> createSkills() {
        EnumMap<SkillType, SkillProgress> skills = new EnumMap<>(SkillType.class);

        for (SkillType skill : SkillType.values()) {
            skills.put(skill, new SkillProgress(skill));
        }

        return skills;
    }

    private static double experienceFactor(SkillType type) {
        return type.isMining() ? MINING_EXPERIENCE_FACTOR : GENERAL_EXPERIENCE_FACTOR;
    }

    private static final class PlayerProgressionData {
        private final EnumMap<SkillType, SkillProgress> skills = createSkills();
        private final Set<Integer> visitedRegions = new HashSet<>();
        private long survivorCooldownUntil;
        private long lastChanceCooldownUntil;

        private EnumMap<SkillType, SkillProgress> skills() {
            return skills;
        }

        private Set<Integer> visitedRegions() {
            return visitedRegions;
        }

        private long survivorCooldownUntil() {
            return survivorCooldownUntil;
        }

        private void setSurvivorCooldownUntil(long survivorCooldownUntil) {
            this.survivorCooldownUntil = survivorCooldownUntil;
        }

        private long lastChanceCooldownUntil() {
            return lastChanceCooldownUntil;
        }

        private void setLastChanceCooldownUntil(long lastChanceCooldownUntil) {
            this.lastChanceCooldownUntil = lastChanceCooldownUntil;
        }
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

            return BASE_EXPERIENCE * Math.pow(experienceFactor(type), level);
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

        static SkillProgress synced(SkillType type, int level, double experience) {
            SkillProgress progress = new SkillProgress(type);
            progress.level = Math.max(initialLevel(type), level);
            progress.experience = Math.max(0.0D, experience);
            return progress;
        }

        private static int initialLevel(SkillType type) {
            return type == SkillType.PLAYER_LEVEL ? 1 : 0;
        }
    }
}
