package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.util.TemperatureHelper;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Servidor → cliente: a temperatura do corpo de uma entidade mudou. */
public class MessageSetTemperature implements CustomPacketPayload {
   public static final Type<MessageSetTemperature> TYPE = new Type<>(FiskHeroes.id("set_temperature"));
   public static final StreamCodec<RegistryFriendlyByteBuf, MessageSetTemperature> STREAM_CODEC = StreamCodec.ofMember(MessageSetTemperature::toBytes, MessageSetTemperature::new);
   private final int id;
   private final float temperature;

   public MessageSetTemperature(LivingEntity entity, float f) {
      this.id = entity.getId();
      this.temperature = f;
   }

   private MessageSetTemperature(RegistryFriendlyByteBuf buf) {
      this.id = buf.readInt();
      this.temperature = buf.readFloat();
   }

   public void toBytes(RegistryFriendlyByteBuf buf) {
      buf.writeInt(this.id);
      buf.writeFloat(this.temperature);
   }

   @Override
   public Type<MessageSetTemperature> type() {
      return TYPE;
   }

   public static void handle(MessageSetTemperature msg, IPayloadContext context) {
      Entity entity = context.player().level().getEntity(msg.id);
      if (entity instanceof LivingEntity living) {
         TemperatureHelper.setTemperature(living, msg.temperature);
      }
   }
}
