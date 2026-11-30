package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.interaction.Interaction;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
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
        registrar.playBidirectional(MessageInteraction.TYPE, MessageInteraction.STREAM_CODEC, MessageInteraction::handle);
        registrar.playBidirectional(MessageKeyFuncPress.TYPE, MessageKeyFuncPress.STREAM_CODEC, MessageKeyFuncPress::handle);
        registrar.playToClient(MessageForceSlow.TYPE, MessageForceSlow.STREAM_CODEC, MessageForceSlow::handle);
        registrar.playToClient(MessageOnGround.TYPE, MessageOnGround.STREAM_CODEC, MessageOnGround::handle);
        registrar.playToClient(MessageSetTemperature.TYPE, MessageSetTemperature.STREAM_CODEC, MessageSetTemperature::handle);
        registrar.playToClient(MessageUpdateWornSuit.TYPE, MessageUpdateWornSuit.STREAM_CODEC, MessageUpdateWornSuit::handle);
    }

    public static void sendToServer(CustomPacketPayload payload) {
        PacketDistributor.sendToServer(payload);
    }

    /**
     * Port: o PacketDistributor da NeoForge lança exceção se o outro lado não tiver o canal (um jogador sem a conexão
     * negociada, como o jogador falso dos GameTests). O SimpleNetworkWrapper do 1.7.10 só ignorava; aqui também.
     */
    public static void sendTo(CustomPacketPayload payload, ServerPlayer player) {
        if (player.connection != null && player.connection.hasChannel(payload)) {
            PacketDistributor.sendToPlayer(player, payload);
        }
    }

    public static void sendToDimension(CustomPacketPayload payload, Level level) {
        if (level instanceof ServerLevel serverLevel) {
            for (ServerPlayer player : serverLevel.players()) {
                sendTo(payload, player);
            }
        }
    }

    /** Era o sendToAllAround(msg, TargetPoint) do wrapper. */
    public static void sendToAllAround(CustomPacketPayload payload, Level level, Interaction.TargetPoint target) {
        if (level instanceof ServerLevel serverLevel) {
            ServerLevel targetLevel = serverLevel.getServer().getLevel(target.dimension());
            if (targetLevel != null) {
                double rangeSq = target.range() * target.range();
                for (ServerPlayer player : targetLevel.players()) {
                    if (player.distanceToSqr(target.x(), target.y(), target.z()) < rangeSq) {
                        sendTo(payload, player);
                    }
                }
            }
        }
    }

    public static void sendToAll(CustomPacketPayload payload) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server != null) {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                sendTo(payload, player);
            }
        }
    }
}
