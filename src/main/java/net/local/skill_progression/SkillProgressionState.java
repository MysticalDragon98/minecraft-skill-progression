package net.local.skill_progression;

import java.util.EnumMap;
import java.util.Map;

public final class SkillProgressionState {
    private static final double BASE_EXPERIENCE = 10.0D;
    private static final double EXPERIENCE_FACTOR = 1.21D;
    private static final Map<SkillType, SkillProgress> SKILLS = new EnumMap<>(SkillType.class);

    static {
        for (SkillType skill : SkillType.values()) {
            SKILLS.put(skill, new SkillProgress(skill));
        }
    }

    private SkillProgressionState() {
    }

    public static Iterable<SkillProgress> skills() {
        return SKILLS.values();
    }

    public static final class SkillProgress {
        private final SkillType type;
        private int level;
        private double experience;

        private SkillProgress(SkillType type) {
            this.type = type;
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
            return BASE_EXPERIENCE * Math.pow(EXPERIENCE_FACTOR, level);
        }

        public double progress() {
            return Math.min(1.0D, experience / experienceToNextLevel());
        }
    }
}
