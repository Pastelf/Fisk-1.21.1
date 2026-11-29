package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.data.SHPlayerData;
import com.fiskmods.heroes.common.hero.HeroIteration;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Servidor → cliente: o traje que um jogador passou a vestir (ou null, se tirou). */
public class MessageUpdateWornSuit implements CustomPacketPayload {
   public static final Type<MessageUpdateWornSuit> TYPE = new Type<>(FiskHeroes.id("update_worn_suit"));
   public static final StreamCodec<RegistryFriendlyByteBuf, MessageUpdateWornSuit> STREAM_CODEC = StreamCodec.ofMember(MessageUpdateWornSuit::toBytes, MessageUpdateWornSuit::new);
   private final int id;
   private final String wornSuit;

   public MessageUpdateWornSuit(Player player, HeroIteration iter) {
      this.id = player.getId();
      this.wornSuit = iter != null ? iter.getName() : null;
   }

   private MessageUpdateWornSuit(RegistryFriendlyByteBuf buf) {
      this.id = buf.readInt();
      this.wornSuit = buf.readBoolean() ? buf.readUtf() : null;
   }

   public void toBytes(RegistryFriendlyByteBuf buf) {
      buf.writeInt(this.id);
      buf.writeBoolean(this.wornSuit != null);
      if (this.wornSuit != null) {
         buf.writeUtf(this.wornSuit);
      }
   }

   @Override
   public Type<MessageUpdateWornSuit> type() {
      return TYPE;
   }

   public static void handle(MessageUpdateWornSuit msg, IPayloadContext context) {
      Entity entity = context.player().level().getEntity(msg.id);
      if (entity instanceof Player player) {
         SHPlayerData.getData(player).wornSuit = msg.wornSuit != null ? HeroIteration.get(msg.wornSuit) : null;
      }
   }
}
