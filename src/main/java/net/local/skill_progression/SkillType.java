package net.local.skill_progression;

public enum SkillType {
    HAND_MINING("Picado a mano", 0xFF8ED6FF),
    SHOVEL_DIGGING("Cavado con pala", 0xFFC9A46A),
    AXE_CHOPPING("Talado con hacha", 0xFF7DCD85),
    PICKAXE_MINING("Minado con pico", 0xFFD4D6DD),
    SWORD_COMBAT("Espada", 0xFFFF6B6B),
    AXE_COMBAT("Hacha", 0xFFFFA94D),
    BOW_COMBAT("Arco", 0xFF4DABF7),
    HOE_COMBAT("Azada", 0xFFB197FC),
    PICKAXE_COMBAT("Pico", 0xFFA5D8FF),
    MACE_COMBAT("Maza", 0xFFFFD43B),
    TRIDENT_COMBAT("Tridente", 0xFF66D9E8),
    CROSSBOW_COMBAT("Ballesta", 0xFFB2F2BB),
    PLAYER_LEVEL("Jugador", 0xFFFFFFFF);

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

    public boolean isMining() {
        return this == HAND_MINING
                || this == SHOVEL_DIGGING
                || this == AXE_CHOPPING
                || this == PICKAXE_MINING;
    }

    public boolean isCombat() {
        return this == SWORD_COMBAT
                || this == AXE_COMBAT
                || this == BOW_COMBAT
                || this == HOE_COMBAT
                || this == PICKAXE_COMBAT
                || this == MACE_COMBAT
                || this == TRIDENT_COMBAT
                || this == CROSSBOW_COMBAT;
    }
}
