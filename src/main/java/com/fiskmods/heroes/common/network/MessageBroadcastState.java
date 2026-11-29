package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.data.SHPlayerData;
import com.fiskmods.heroes.common.data.var.DataContainer;
import com.fiskmods.heroes.common.data.var.DataSyncer;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.pack.HeroPackLoader;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Servidor → cliente: estado completo de um jogador (DataVars e traje vestido).
 * Port: no original vinha de MessageSyncBase, que também levava flechas, trajes de vaidade, efeitos,
 * temperatura e os dados do FiskTag.
 * STUB(port): esses campos extras voltam junto com os sistemas deles.
 */
public class MessageBroadcastState implements CustomPacketPayload {
   public static final Type<MessageBroadcastState> TYPE = new Type<>(FiskHeroes.id("broadcast_state"));
   public static final StreamCodec<RegistryFriendlyByteBuf, MessageBroadcastState> STREAM_CODEC = StreamCodec.ofMember(MessageBroadcastState::toBytes, MessageBroadcastState::new);
   private int id;
   private DataContainer dataContainer;
   private String wornSuit;
   private boolean isReloading;

   public MessageBroadcastState(Player player) {
      SHPlayerData data = SHPlayerData.getData(player);
      this.id = player.getId();
      this.dataContainer = data.dataContainer;
      this.wornSuit = data.wornSuit != null ? data.wornSuit.getName() : null;
   }

   private MessageBroadcastState(RegistryFriendlyByteBuf buf) {
      HeroPackLoader.loaded().ifPresent(() -> {
         this.id = buf.readInt();
         this.wornSuit = buf.readBoolean() ? buf.readUtf() : null;
         this.dataContainer = new DataContainer(DataSyncer.PLAYER);
         this.dataContainer.fromBytes(buf);
      }, () -> {
         this.isReloading = true;
         buf.skipBytes(buf.readableBytes());
      });
   }

   public void toBytes(RegistryFriendlyByteBuf buf) {
      buf.writeInt(this.id);
      buf.writeBoolean(this.wornSuit != null);
      if (this.wornSuit != null) {
         buf.writeUtf(this.wornSuit);
      }
      this.dataContainer.toBytes(buf);
   }

   @Override
   public Type<MessageBroadcastState> type() {
      return TYPE;
   }

   public static void handle(MessageBroadcastState msg, IPayloadContext context) {
      if (msg.isReloading) {
         return;
      }

      Entity entity = context.player().level().getEntity(msg.id);
      if (entity instanceof Player player) {
         SHPlayerData data = SHPlayerData.getData(player);
         data.dataContainer = msg.dataContainer;
         data.wornSuit = msg.wornSuit != null ? HeroIteration.get(msg.wornSuit) : null;
      }
   }
}
