package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.network.payload.SyncEntityDataPayload;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * Rede. No original eram 50 mensagens via SimpleNetworkWrapper (SHNetworkManager).
 * Cada uma vira um record {@code CustomPacketPayload} com StreamCodec, registrado aqui.
 */
public final class SHNetworkManager {
    public static final String PROTOCOL = "1";

    private SHNetworkManager() {
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(FiskHeroes.MODID).versioned(PROTOCOL);

        registrar.playToClient(SyncEntityDataPayload.TYPE, SyncEntityDataPayload.STREAM_CODEC, SyncEntityDataPayload::handle);
    }
}
