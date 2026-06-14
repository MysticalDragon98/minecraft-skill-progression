package net.local.skill_progression;

public enum SkillType {
    HAND_MINING("Picado a mano", 0xFF8ED6FF),
    SHOVEL_DIGGING("Cavado con pala", 0xFFC9A46A),
    AXE_CHOPPING("Talado con hacha", 0xFF7DCD85),
    PICKAXE_MINING("Minado con pico", 0xFFD4D6DD);

    private final String displayName;
    private final int color;

    SkillType(String displayName, int color) {
        this.displayName = displayName;
        this.color = color;
    }

    public String displayName() {
        return displayName;
    }

    public int color() {
        return color;
    }
}
