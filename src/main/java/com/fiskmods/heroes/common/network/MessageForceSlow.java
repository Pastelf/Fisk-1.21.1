package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.event.TickrateHandler;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Servidor → cliente: o valor do /forceslow. Port: o ritmo em si já chega pelo tick rate do vanilla; isto só mantém o
 * {@code forceSlow} do cliente igual ao do servidor (no original o cliente calculava o próprio ritmo com ele).
 */
public class MessageForceSlow implements CustomPacketPayload {
   public static final Type<MessageForceSlow> TYPE = new Type<>(FiskHeroes.id("force_slow"));
   public static final StreamCodec<RegistryFriendlyByteBuf, MessageForceSlow> STREAM_CODEC = StreamCodec.ofMember(MessageForceSlow::toBytes, MessageForceSlow::new);
   private final float forceSlow;

   public MessageForceSlow(float f) {
      this.forceSlow = f;
   }

   private MessageForceSlow(RegistryFriendlyByteBuf buf) {
      this.forceSlow = buf.readFloat();
   }

   public void toBytes(RegistryFriendlyByteBuf buf) {
      buf.writeFloat(this.forceSlow);
   }

   @Override
   public Type<MessageForceSlow> type() {
      return TYPE;
   }

   public static void handle(MessageForceSlow msg, IPayloadContext context) {
      // Port: no singleplayer o servidor integrado divide a instância; o valor já é o mesmo.
      TickrateHandler.INSTANCE.forceSlow = msg.forceSlow;
   }
}
