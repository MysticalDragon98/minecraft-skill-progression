package net.local.skill_progression;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.MinecraftServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

public class SkillProgressionMod implements ModInitializer {
    public static final String MOD_ID = "skill-progression";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    private static final int DISCONNECTED_PLAYER_CLEANUP_DELAY_TICKS = 20;

    @Override
    public void onInitialize() {
        Map<UUID, Integer> pendingPlayerCleanups = new HashMap<>();

        SkillProgressionNetworking.registerPayloads();
        MobProgressionApplier.register();
        PlayerProgressionApplier.register();

        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, blockEntity) -> {
            if (world.isClientSide()) {
                return;
            }

            SkillType skill = SkillMiningRules.matchingSkill(player, state);

            if (skill != null) {
                SkillProgressionState.addExperience(player, skill, SkillMiningRules.EXPERIENCE_PER_BLOCK);
            }
        });

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            pendingPlayerCleanups.remove(handler.getPlayer().getUUID());
            SkillProgressionNetworking.sync(handler.getPlayer());
        });
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            UUID uuid = handler.getPlayer().getUUID();
            PlayerProgressionApplier.clearTransientState(uuid);
            pendingPlayerCleanups.put(uuid, server.getTickCount() + DISCONNECTED_PLAYER_CLEANUP_DELAY_TICKS);
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            cleanupDisconnectedPlayers(server, pendingPlayerCleanups);

            if (server.getTickCount() % 40 == 0) {
                for (var player : server.getPlayerList().getPlayers()) {
                    SkillProgressionNetworking.sync(player);
                }
            }
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            pendingPlayerCleanups.clear();
            PlayerProgressionApplier.clearTransientState();
            SkillProgressionState.clearServerData();
        });

        LOGGER.info("{} loaded", MOD_ID);
    }

    private static void cleanupDisconnectedPlayers(MinecraftServer server, Map<UUID, Integer> pendingPlayerCleanups) {
        int tick = server.getTickCount();
        Iterator<Map.Entry<UUID, Integer>> iterator = pendingPlayerCleanups.entrySet().iterator();

        while (iterator.hasNext()) {
            Map.Entry<UUID, Integer> entry = iterator.next();

            if (tick < entry.getValue()) {
                continue;
            }

            UUID uuid = entry.getKey();
            boolean playerOnline = server.getPlayerList().getPlayers().stream()
                    .anyMatch(player -> player.getUUID().equals(uuid));

            if (!playerOnline) {
                SkillProgressionState.forget(uuid);
                PlayerProgressionApplier.clearTransientState(uuid);
            }

            iterator.remove();
        }
    }
}
