package com.fiskmods.heroes.common.network.payload;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.data.SHAttachments;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Servidor → cliente: sincroniza os dados de herói de uma entidade.
 * Modelo para portar as demais mensagens (no original: DataSyncer/MessageUpdateData etc.).
 */
public record SyncEntityDataPayload(int entityId, CompoundTag data) implements CustomPacketPayload {
    public static final Type<SyncEntityDataPayload> TYPE = new Type<>(FiskHeroes.id("sync_entity_data"));

    public static final StreamCodec<FriendlyByteBuf, SyncEntityDataPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, SyncEntityDataPayload::entityId,
            ByteBufCodecs.COMPOUND_TAG, SyncEntityDataPayload::data,
            SyncEntityDataPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SyncEntityDataPayload payload, IPayloadContext context) {
        Entity entity = context.player().level().getEntity(payload.entityId());
        if (entity == null) {
            return;
        }
        var provider = entity.registryAccess();
        if (entity instanceof Player) {
            entity.getData(SHAttachments.PLAYER_DATA).deserializeNBT(provider, payload.data());
        } else {
            entity.getData(SHAttachments.ENTITY_DATA).deserializeNBT(provider, payload.data());
        }
    }
}
