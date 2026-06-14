package net.local.skill_progression;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.List;

public final class SkillProgressionNetworking {
    private SkillProgressionNetworking() {
    }

    public static void registerPayloads() {
        PayloadTypeRegistry.clientboundPlay().register(SkillSyncPayload.TYPE, SkillSyncPayload.CODEC);
    }

    public static void sync(Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            sync(serverPlayer);
        }
    }

    public static void sync(ServerPlayer player) {
        if (ServerPlayNetworking.canSend(player, SkillSyncPayload.TYPE)) {
            ServerPlayNetworking.send(player, SkillSyncPayload.from(player));
        }
    }

    public record SkillSyncPayload(List<SkillProgressionState.SkillProgress> skills) implements CustomPacketPayload {
        public static final Type<SkillSyncPayload> TYPE = new Type<>(
                Identifier.fromNamespaceAndPath(SkillProgressionMod.MOD_ID, "skill_sync")
        );
        public static final StreamCodec<RegistryFriendlyByteBuf, SkillSyncPayload> CODEC = StreamCodec.ofMember(
                SkillSyncPayload::write,
                SkillSyncPayload::read
        );

        private static SkillSyncPayload from(Player player) {
            return new SkillSyncPayload(SkillProgressionState.skillSnapshot(player));
        }

        private void write(RegistryFriendlyByteBuf buffer) {
            buffer.writeVarInt(skills.size());

            for (SkillProgressionState.SkillProgress skill : skills) {
                buffer.writeEnum(skill.type());
                buffer.writeVarInt(skill.level());
                buffer.writeDouble(skill.experience());
            }
        }

        private static SkillSyncPayload read(RegistryFriendlyByteBuf buffer) {
            int count = buffer.readVarInt();
            List<SkillProgressionState.SkillProgress> skills = new ArrayList<>(count);

            for (int index = 0; index < count; index++) {
                SkillType type = buffer.readEnum(SkillType.class);
                int level = buffer.readVarInt();
                double experience = buffer.readDouble();
                skills.add(SkillProgressionState.SkillProgress.synced(type, level, experience));
            }

            return new SkillSyncPayload(skills);
        }

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }
}
