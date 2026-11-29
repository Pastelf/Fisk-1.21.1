package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.FiskHeroes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Servidor → cliente: se uma entidade com traje está no chão (o cliente não recebe isso dos outros jogadores). */
public class MessageOnGround implements CustomPacketPayload {
   public static final Type<MessageOnGround> TYPE = new Type<>(FiskHeroes.id("on_ground"));
   public static final StreamCodec<RegistryFriendlyByteBuf, MessageOnGround> STREAM_CODEC = StreamCodec.ofMember(MessageOnGround::toBytes, MessageOnGround::new);
   private final int id;
   private final boolean onGround;

   public MessageOnGround(Entity entity) {
      this.id = entity.getId();
      this.onGround = entity.onGround();
   }

   private MessageOnGround(RegistryFriendlyByteBuf buf) {
      int i = buf.readInt();
      this.onGround = (i >> 31 & 1) == 1;
      this.id = i & Integer.MAX_VALUE;
   }

   public void toBytes(RegistryFriendlyByteBuf buf) {
      buf.writeInt(this.id & Integer.MAX_VALUE | (this.onGround ? Integer.MIN_VALUE : 0));
   }

   @Override
   public Type<MessageOnGround> type() {
      return TYPE;
   }

   public static void handle(MessageOnGround msg, IPayloadContext context) {
      Entity entity = context.player().level().getEntity(msg.id);
      if (entity != null) {
         entity.setOnGround(msg.onGround);
      }
   }
}
