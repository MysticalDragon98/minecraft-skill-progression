package net.local.skill_progression;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public enum MobScalingProfile {
    ZOMBIE(EntityType.ZOMBIE, 1.00D, 0.030D, 1.00D, 0.35D, 1.00D, 0.60D, 1.00D, 0.015D, 0.020D, 0.010D, roles(MobRole.TANK, MobRole.HORDE), perks("Empuje", "Llamado", "Regeneracion en oscuridad", "Puertas rapidas", "Invoca refuerzo")),
    BABY_ZOMBIE(EntityType.ZOMBIE, 1.25D, 0.020D, 0.80D, 0.25D, 0.50D, 0.35D, 0.90D, 0.010D, 0.020D, 0.000D, roles(MobRole.FAST, MobRole.HORDE), perks("Esquiva", "Mini retroceso", "Sprint corto", "Dificil de detectar", "Acompanante")),
    ZOMBIE_VILLAGER(EntityType.ZOMBIE_VILLAGER, 1.00D, 0.025D, 1.00D, 0.32D, 1.10D, 0.65D, 1.05D, 0.015D, 0.018D, 0.012D, roles(MobRole.TANK, MobRole.HORDE), perks("Persigue aldeanos", "Defensa de aldea", "Infeccion rapida", "Resiste golems", "Nube de debilidad")),
    DROWNED(EntityType.DROWNED, 1.00D, 0.015D, 1.00D, 0.30D, 1.00D, 0.70D, 1.05D, 0.012D, 0.018D, 0.010D, roles(MobRole.TANK, MobRole.CONTROL), perks("Nado agresivo", "Lentitud bajo agua", "Arrastre", "Mas tridentes", "Disparo cargado")),
    HUSK(EntityType.HUSK, 0.95D, 0.025D, 1.10D, 0.35D, 1.20D, 0.55D, 1.00D, 0.010D, 0.020D, 0.012D, roles(MobRole.TANK, MobRole.CONTROL), perks("Hambre extendida", "Fuego parcial", "Hambre y lentitud", "Bonus diurno", "Nube de arena")),
    SKELETON(EntityType.SKELETON, 1.00D, 0.015D, 1.00D, 0.25D, 1.00D, 0.35D, 1.00D, 0.012D, 0.000D, 0.000D, roles(MobRole.RANGED), perks("Precision", "Disparo en retirada", "Flecha perforante", "Reposicion", "Rafaga")),
    STRAY(EntityType.STRAY, 0.95D, 0.012D, 1.00D, 0.22D, 1.00D, 0.38D, 1.00D, 0.010D, 0.000D, 0.000D, roles(MobRole.RANGED, MobRole.CONTROL), perks("Lentitud extendida", "Reduce salto", "Hielo temporal", "Defensa fria", "Congelacion")),
    BOGGED(EntityType.BOGGED, 0.90D, 0.010D, 0.90D, 0.20D, 0.90D, 0.35D, 1.00D, 0.010D, 0.000D, 0.000D, roles(MobRole.RANGED, MobRole.CONTROL), perks("Veneno extendido", "Debilidad", "Particulas toxicas", "Camuflaje", "Flecha toxica")),
    CREEPER(EntityType.CREEPER, 1.00D, 0.020D, 1.00D, 0.035D, 1.00D, 0.45D, 1.00D, 0.012D, 0.000D, 0.000D, roles(MobRole.EXPLOSIVE), perks("Ignicion rapida", "Sonido reducido", "Ignicion lejana", "Carga posible", "Fuego residual")),
    SPIDER(EntityType.SPIDER, 1.10D, 0.025D, 1.00D, 0.25D, 1.00D, 0.45D, 1.00D, 0.010D, 0.012D, 0.000D, roles(MobRole.FAST), perks("Trepa rapido", "Salto ofensivo", "Esquiva", "Ataque desde arriba", "Telarana temporal")),
    CAVE_SPIDER(EntityType.CAVE_SPIDER, 1.15D, 0.020D, 0.80D, 0.22D, 0.70D, 0.35D, 1.00D, 0.010D, 0.012D, 0.000D, roles(MobRole.FAST, MobRole.CONTROL), perks("Veneno extendido", "Agresion estrecha", "Veneno y lentitud", "Salto desde pared", "Telarana al golpear")),
    SLIME(EntityType.SLIME, 1.00D, 0.015D, 1.00D, 0.25D, 1.00D, 0.60D, 1.00D, 0.010D, 0.020D, 0.000D, roles(MobRole.HORDE), perks("Salto largo", "Empuje", "Hijos resistentes", "Baba lenta", "Hijos heredan nivel")),
    WITCH(EntityType.WITCH, 1.00D, 0.010D, 1.00D, 0.25D, 1.00D, 0.45D, 1.00D, 0.010D, 0.000D, 0.010D, roles(MobRole.CONTROL), perks("Defensa rapida", "Debilidad", "Cura cercana", "Resiste proyectiles", "Pocion ampliada")),
    PHANTOM(EntityType.PHANTOM, 1.00D, 0.020D, 1.00D, 0.28D, 1.00D, 0.40D, 1.00D, 0.015D, 0.020D, 0.000D, roles(MobRole.FAST), perks("Ataque frecuente", "Retirada", "Mareo", "Grupo coordinado", "Picada fuerte")),
    SILVERFISH(EntityType.SILVERFISH, 1.15D, 0.020D, 0.70D, 0.20D, 0.40D, 0.30D, 0.80D, 0.010D, 0.010D, 0.000D, roles(MobRole.FAST, MobRole.HORDE), perks("Llamado rapido", "Esquiva al dano", "Se esconde", "Dano en grupo", "Oleada al morir")),
    ENDERMITE(EntityType.ENDERMITE, 1.20D, 0.020D, 0.70D, 0.22D, 0.40D, 0.28D, 0.80D, 0.010D, 0.010D, 0.000D, roles(MobRole.FAST, MobRole.CONTROL), perks("Hitbox agresiva", "Micro teleport", "Atrae endermen", "Desorienta", "Duplicacion")),
    GUARDIAN(EntityType.GUARDIAN, 1.00D, 0.012D, 1.00D, 0.30D, 1.00D, 0.55D, 1.00D, 0.012D, 0.000D, 0.010D, roles(MobRole.RANGED, MobRole.CONTROL), perks("Laser rapido", "Espinas", "Fatiga minera", "Defensa de monumento", "Laser encadenado")),
    ELDER_GUARDIAN(EntityType.ELDER_GUARDIAN, 0.80D, 0.008D, 1.30D, 0.35D, 2.50D, 0.80D, 1.20D, 0.010D, 0.010D, 0.020D, roles(MobRole.TANK, MobRole.RANGED, MobRole.CONTROL, MobRole.BOSS), perks("Fatiga larga", "Anti proyectiles", "Mejora guardianes", "Pulso acuatico", "Escudo temporal")),
    BREEZE(EntityType.BREEZE, 1.15D, 0.020D, 0.90D, 0.22D, 1.00D, 0.40D, 1.00D, 0.012D, 0.035D, 0.000D, roles(MobRole.FAST, MobRole.CONTROL), perks("Salto frecuente", "Wind charge fuerte", "Desactiva mecanismos", "Esquiva proyectiles", "Rafaga circular")),
    CREAKING(EntityType.CREAKING, 1.00D, 0.018D, 1.00D, 0.30D, 1.00D, 0.50D, 1.00D, 0.015D, 0.010D, 0.010D, roles(MobRole.CONTROL), perks("Rapido sin mirada", "Persecucion rapida", "Apaga luces", "Corazon oculto", "Raices")),
    PILLAGER(EntityType.PILLAGER, 1.00D, 0.015D, 1.00D, 0.25D, 1.00D, 0.40D, 1.00D, 0.012D, 0.000D, 0.000D, roles(MobRole.RANGED), perks("Precision", "Retrocede", "Knockback", "Refuerzos raid", "Doble disparo")),
    VINDICATOR(EntityType.VINDICATOR, 1.05D, 0.018D, 1.30D, 0.40D, 1.10D, 0.50D, 1.00D, 0.010D, 0.020D, 0.010D, roles(MobRole.TANK), perks("Sprint inicial", "Knockback", "Furia", "Bloqueo frontal", "Golpe pesado")),
    EVOKER(EntityType.EVOKER, 1.00D, 0.008D, 1.00D, 0.35D, 1.00D, 0.45D, 1.00D, 0.010D, 0.000D, 0.010D, roles(MobRole.RANGED, MobRole.CONTROL, MobRole.HORDE), perks("Vex rapido", "Colmillos amplios", "Resistencia illager", "Teleport defensivo", "Vex elite")),
    VEX(EntityType.VEX, 1.20D, 0.018D, 1.00D, 0.30D, 0.60D, 0.30D, 1.00D, 0.010D, 0.018D, 0.000D, roles(MobRole.FAST, MobRole.HORDE), perks("Reposicion", "Mini knockback", "Anti proyectiles", "Ataque grupal", "Invisibilidad")),
    RAVAGER(EntityType.RAVAGER, 0.95D, 0.012D, 1.50D, 0.40D, 2.50D, 0.85D, 1.00D, 0.010D, 0.030D, 0.020D, roles(MobRole.TANK), perks("Rompe obstaculos", "Embestida larga", "Rugido fuerte", "Reduce frontal", "Aturde")),
    BLAZE(EntityType.BLAZE, 1.00D, 0.012D, 1.00D, 0.30D, 1.00D, 0.45D, 1.00D, 0.012D, 0.000D, 0.010D, roles(MobRole.RANGED, MobRole.CONTROL), perks("Fuego largo", "Rafagas precisas", "Aura de fuego", "Anti proyectiles", "Disparo explosivo")),
    GHAST(EntityType.GHAST, 1.00D, 0.010D, 1.00D, 0.30D, 1.00D, 0.50D, 1.00D, 0.015D, 0.000D, 0.000D, roles(MobRole.RANGED, MobRole.EXPLOSIVE), perks("Disparo frecuente", "Proyectil rapido", "Fuego", "Retirada", "Doble proyectil")),
    WITHER_SKELETON(EntityType.WITHER_SKELETON, 1.00D, 0.015D, 1.20D, 0.35D, 1.40D, 0.60D, 1.00D, 0.010D, 0.020D, 0.010D, roles(MobRole.TANK, MobRole.CONTROL), perks("Wither largo", "Fuego y proyectiles", "Reduce curacion", "Aura Wither", "Nube Wither")),
    MAGMA_CUBE(EntityType.MAGMA_CUBE, 1.00D, 0.015D, 1.10D, 0.30D, 1.20D, 0.65D, 1.00D, 0.010D, 0.020D, 0.000D, roles(MobRole.HORDE, MobRole.CONTROL), perks("Salto alto", "Contacto ardiente", "Hijos con vida", "Fuego al caer", "Area al caer")),
    HOGLIN(EntityType.HOGLIN, 1.00D, 0.015D, 1.30D, 0.38D, 1.50D, 0.65D, 1.00D, 0.010D, 0.030D, 0.012D, roles(MobRole.TANK), perks("Embestida lejana", "Knockback vertical", "Resistencia frontal", "Furia", "Lanzamiento")),
    ZOGLIN(EntityType.ZOGLIN, 1.05D, 0.017D, 1.40D, 0.42D, 1.60D, 0.70D, 1.00D, 0.010D, 0.035D, 0.012D, roles(MobRole.TANK), perks("Agresion caotica", "Embestida violenta", "Inmune control", "Velocidad al matar", "Frenesi")),
    PIGLIN_BRUTE(EntityType.PIGLIN_BRUTE, 1.05D, 0.015D, 1.50D, 0.42D, 1.60D, 0.65D, 1.00D, 0.012D, 0.020D, 0.012D, roles(MobRole.TANK), perks("Deteccion lejana", "Ignora oro", "Golpe pesado", "Defensa Bastion", "Furia")),
    PIGLIN(EntityType.PIGLIN, 1.00D, 0.012D, 1.00D, 0.28D, 1.00D, 0.45D, 1.00D, 0.015D, 0.010D, 0.000D, roles(MobRole.RANGED, MobRole.HORDE), perks("Llama aliados", "Precision ballesta", "Persecucion", "Bonus grupo", "Lider")),
    ZOMBIFIED_PIGLIN(EntityType.ZOMBIFIED_PIGLIN, 1.00D, 0.012D, 1.10D, 0.32D, 1.10D, 0.55D, 1.00D, 0.010D, 0.020D, 0.010D, roles(MobRole.TANK, MobRole.HORDE), perks("Llama aliados", "Agresion larga", "Velocidad grupal", "Fuego y knockback", "Horda")),
    ENDERMAN(EntityType.ENDERMAN, 1.10D, 0.015D, 1.20D, 0.35D, 1.50D, 0.55D, 1.00D, 0.012D, 0.020D, 0.010D, roles(MobRole.FAST, MobRole.CONTROL), perks("Teleport frecuente", "Aparece detras", "Anti proyectiles", "Mueve bloques", "Desorienta")),
    SHULKER(EntityType.SHULKER, 1.00D, 0.000D, 1.00D, 0.28D, 1.40D, 0.60D, 1.00D, 0.010D, 0.000D, 0.025D, roles(MobRole.RANGED, MobRole.CONTROL), perks("Proyectil rapido", "Levitacion larga", "Teleport defensivo", "Giro agresivo", "Doble proyectil")),
    WARDEN(EntityType.WARDEN, 1.00D, 0.008D, 2.50D, 0.35D, 5.00D, 0.90D, 1.00D, 0.010D, 0.030D, 0.020D, roles(MobRole.TANK, MobRole.CONTROL, MobRole.BOSS), perks("Vibraciones lejanas", "Sonic boom fuerte", "Oscuridad larga", "Defensa a distancia", "Rugido aturdidor")),
    WITHER(EntityType.WITHER, 1.00D, 0.008D, 2.00D, 0.35D, 4.00D, 0.85D, 1.00D, 0.015D, 0.020D, 0.020D, roles(MobRole.RANGED, MobRole.EXPLOSIVE, MobRole.CONTROL, MobRole.BOSS), perks("Wither largo", "Anti proyectiles", "Invoca wither skeleton", "Nube Wither", "Fase agresiva")),
    ENDER_DRAGON(EntityType.ENDER_DRAGON, 1.00D, 0.006D, 2.00D, 0.30D, 6.00D, 0.90D, 1.00D, 0.010D, 0.020D, 0.010D, roles(MobRole.RANGED, MobRole.EXPLOSIVE, MobRole.HORDE, MobRole.BOSS), perks("Embestidas", "Aliento largo", "Endermen agresivos", "Cristales rapidos", "Fase final"));

    private static final int[] PERK_LEVELS = {5, 10, 20, 35, 50};
    private static final Map<EntityType<?>, MobScalingProfile> BY_TYPE = new HashMap<>();

    static {
        for (MobScalingProfile profile : values()) {
            if (profile != BABY_ZOMBIE) {
                BY_TYPE.put(profile.entityType, profile);
            }
        }
    }

    private final EntityType<?> entityType;
    private final double speedInitialMultiplier;
    private final double speedGrowth;
    private final double attackInitialMultiplier;
    private final double attackGrowth;
    private final double healthInitialMultiplier;
    private final double healthGrowth;
    private final double rangeInitialMultiplier;
    private final double rangeGrowth;
    private final double knockbackGrowth;
    private final double armorGrowth;
    private final EnumSet<MobRole> roles;
    private final String[] perks;

    MobScalingProfile(
            EntityType<?> entityType,
            double speedInitialMultiplier,
            double speedGrowth,
            double attackInitialMultiplier,
            double attackGrowth,
            double healthInitialMultiplier,
            double healthGrowth,
            double rangeInitialMultiplier,
            double rangeGrowth,
            double knockbackGrowth,
            double armorGrowth,
            EnumSet<MobRole> roles,
            String[] perks
    ) {
        this.entityType = entityType;
        this.speedInitialMultiplier = speedInitialMultiplier;
        this.speedGrowth = speedGrowth;
        this.attackInitialMultiplier = attackInitialMultiplier;
        this.attackGrowth = attackGrowth;
        this.healthInitialMultiplier = healthInitialMultiplier;
        this.healthGrowth = healthGrowth;
        this.rangeInitialMultiplier = rangeInitialMultiplier;
        this.rangeGrowth = rangeGrowth;
        this.knockbackGrowth = knockbackGrowth;
        this.armorGrowth = armorGrowth;
        this.roles = roles;
        this.perks = perks;
    }

    public static Optional<MobScalingProfile> profileFor(LivingEntity entity) {
        if (entity.getType() == EntityType.ZOMBIE && entity.isBaby()) {
            return Optional.of(BABY_ZOMBIE);
        }

        return Optional.ofNullable(BY_TYPE.get(entity.getType()));
    }

    public EntityType<?> entityType() {
        return entityType;
    }

    public double speedInitialMultiplier() {
        return speedInitialMultiplier;
    }

    public double speedGrowth() {
        return speedGrowth;
    }

    public double attackInitialMultiplier() {
        return attackInitialMultiplier;
    }

    public double attackGrowth() {
        return attackGrowth;
    }

    public double healthInitialMultiplier() {
        return healthInitialMultiplier;
    }

    public double healthGrowth() {
        return healthGrowth;
    }

    public double rangeInitialMultiplier() {
        return rangeInitialMultiplier;
    }

    public double rangeGrowth() {
        return rangeGrowth;
    }

    public double knockbackGrowth() {
        return knockbackGrowth;
    }

    public double armorGrowth() {
        return armorGrowth;
    }

    public boolean hasRole(MobRole role) {
        return roles.contains(role);
    }

    public boolean isBoss() {
        return roles.contains(MobRole.BOSS);
    }

    public String firstUnlockedPerk(int level) {
        String unlocked = null;

        for (int index = 0; index < PERK_LEVELS.length; index++) {
            if (level >= PERK_LEVELS[index]) {
                unlocked = perks[index];
            }
        }

        return unlocked;
    }

    public enum MobRole {
        TANK,
        FAST,
        RANGED,
        CONTROL,
        HORDE,
        EXPLOSIVE,
        BOSS
    }

    private static EnumSet<MobRole> roles(MobRole first, MobRole... rest) {
        EnumSet<MobRole> roles = EnumSet.of(first);

        for (MobRole role : rest) {
            roles.add(role);
        }

        return roles;
    }

    private static String[] perks(String level5, String level10, String level20, String level35, String level50) {
        return new String[] {level5, level10, level20, level35, level50};
    }
}
