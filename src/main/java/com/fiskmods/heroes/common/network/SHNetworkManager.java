package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.FiskHeroes;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * Rede. No original eram 50 mensagens via SimpleNetworkWrapper (o campo {@code wrapper}).
 * Cada uma vira um {@link CustomPacketPayload} com StreamCodec, registrado aqui; os métodos
 * {@code sendTo*} substituem os do wrapper.
 */
public final class SHNetworkManager {
    public static final String PROTOCOL = "1";

    private SHNetworkManager() {
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(FiskHeroes.MODID).versioned(PROTOCOL);

        registrar.playToClient(MessageData.Broadcast.TYPE, MessageData.Broadcast.STREAM_CODEC, MessageData.Broadcast::handle);
        registrar.playBidirectional(MessageData.Sync.TYPE, MessageData.Sync.STREAM_CODEC, MessageData.Sync::handle);
        registrar.playToClient(MessageBroadcastState.TYPE, MessageBroadcastState.STREAM_CODEC, MessageBroadcastState::handle);
        registrar.playToClient(MessageUpdateWornSuit.TYPE, MessageUpdateWornSuit.STREAM_CODEC, MessageUpdateWornSuit::handle);
    }

    public static void sendToServer(CustomPacketPayload payload) {
        PacketDistributor.sendToServer(payload);
    }

    public static void sendTo(CustomPacketPayload payload, ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, payload);
    }

    public static void sendToDimension(CustomPacketPayload payload, Level level) {
        if (level instanceof ServerLevel serverLevel) {
            PacketDistributor.sendToPlayersInDimension(serverLevel, payload);
        }
    }

    public static void sendToAll(CustomPacketPayload payload) {
        PacketDistributor.sendToAllPlayers(payload);
    }
}
