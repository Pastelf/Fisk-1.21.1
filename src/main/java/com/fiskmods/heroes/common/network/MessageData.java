package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.data.var.DataContainer;
import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.pack.HeroPackLoader;
import com.fiskmods.heroes.util.SaveHelper;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.Entity;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Sincronização das DataVars de uma entidade.
 * Port: era uma AbstractMessage com duas subclasses; agora são dois payloads, com os mesmos nomes.
 * Se um reload de heropacks estiver em andamento, a mensagem é descartada (os IDs das variáveis mudam).
 */
@SuppressWarnings({"rawtypes", "unchecked"})
public final class MessageData {
   private MessageData() {
   }

   private static Entity getEntity(IPayloadContext context, int id) {
      return context.player().level().getEntity(id);
   }

   /** Servidor → cliente: todas as variáveis de uma entidade (quando o jogador passa a vê-la). */
   public static class Broadcast implements CustomPacketPayload {
      public static final Type<Broadcast> TYPE = new Type<>(FiskHeroes.id("data_broadcast"));
      public static final StreamCodec<RegistryFriendlyByteBuf, Broadcast> STREAM_CODEC = StreamCodec.ofMember(Broadcast::toBytes, Broadcast::new);
      protected int id;
      protected Map<DataVar, Object> data;
      private boolean isReloading;

      public Broadcast(Entity entity) {
         this.id = entity.getId();
         this.data = DataContainer.get(entity).getData();
      }

      private Broadcast(RegistryFriendlyByteBuf buf) {
         HeroPackLoader.loaded().ifPresent(() -> {
            this.id = buf.readInt();
            DataContainer.fromBytes(buf, this.data = new HashMap<>());
         }, () -> {
            this.isReloading = true;
            buf.skipBytes(buf.readableBytes()); // port: o vanilla recusa pacotes com bytes sobrando
         });
      }

      public void toBytes(RegistryFriendlyByteBuf buf) {
         buf.writeInt(this.id);
         DataContainer.toBytes(buf, this.data);
      }

      @Override
      public Type<Broadcast> type() {
         return TYPE;
      }

      public static void handle(Broadcast msg, IPayloadContext context) {
         if (!msg.isReloading) {
            Entity entity = getEntity(context, msg.id);
            DataContainer c;
            if (entity != null && (c = DataContainer.get(entity)) != null) {
               msg.data.forEach(c::put);
            }
         }
      }
   }

   /** Nos dois sentidos: só as variáveis que mudaram. */
   public static class Sync implements CustomPacketPayload {
      public static final Type<Sync> TYPE = new Type<>(FiskHeroes.id("data_sync"));
      public static final StreamCodec<RegistryFriendlyByteBuf, Sync> STREAM_CODEC = StreamCodec.ofMember(Sync::toBytes, Sync::new);
      protected int id;
      protected Map<DataVar, Object> data;
      private boolean isReloading;
      private LogicalSide fromSide;

      private Sync(Entity entity, Map<DataVar, Object> map, LogicalSide from) {
         this.id = entity.getId();
         this.data = map;
         this.fromSide = from;
      }

      public Sync(Entity entity, Map<DataVar, Object> map) {
         this(entity, map, entity.level().isClientSide ? LogicalSide.CLIENT : LogicalSide.SERVER);
      }

      private Sync(RegistryFriendlyByteBuf buf) {
         HeroPackLoader.loaded().ifPresent(() -> {
            this.id = buf.readInt();
            this.fromSide = LogicalSide.values()[buf.readByte() & 1];
            this.data = new LinkedHashMap<>();
            int l = buf.readUnsignedShort();

            for (int i = 0; i < l; i++) {
               int id = buf.readUnsignedShort();
               DataVar type = DataVar.REGISTRY.getObjectById(id);
               if (type == null) {
                  throw new IllegalStateException("Unknown data variable with id " + id);
               }

               this.data.put(type, SaveHelper.fromBytes(buf, type.getTypeClass()));
            }
         }, () -> {
            this.isReloading = true;
            buf.skipBytes(buf.readableBytes());
         });
      }

      public void toBytes(RegistryFriendlyByteBuf buf) {
         buf.writeInt(this.id);
         buf.writeByte(this.fromSide.ordinal());
         buf.writeShort(this.data.size());

         for (Entry<DataVar, Object> e : this.data.entrySet()) {
            int id = DataVar.REGISTRY.getIDForObject(e.getKey());
            if (id < 0) {
               throw new IllegalStateException("Unknown data variable missing id: " + e.getKey().getRegistryName());
            }

            buf.writeShort(id);
            SaveHelper.toBytes(buf, e.getValue());
         }
      }

      @Override
      public Type<Sync> type() {
         return TYPE;
      }

      public static void handle(Sync msg, IPayloadContext context) {
         if (msg.isReloading) {
            return;
         }

         Entity entity = getEntity(context, msg.id);
         if (entity == null) {
            return;
         }

         boolean onClient = context.flow().isClientbound();
         // Port: no servidor, só aceita variáveis da própria entidade do jogador que mandou (o original aceitava qualquer id)
         if (!onClient && entity != context.player()) {
            FiskHeroes.LOGGER.warn("Player {} tried to set data on another entity ({})!", context.player().getName().getString(), entity);
            return;
         }

         if (!onClient || !msg.fromSide.isClient() || !FiskHeroes.proxy.isClientPlayer(entity)) {
            Map<DataVar, Object> map = new LinkedHashMap<>();
            LogicalSide senderSide = onClient ? LogicalSide.SERVER : LogicalSide.CLIENT;

            for (Entry<DataVar, Object> e : msg.data.entrySet()) {
               if (!e.getKey().hasPerms(senderSide)) {
                  FiskHeroes.LOGGER.warn("Player {} tried to set {} to {} on illegal side {}!", entity.getName().getString(), e.getKey(), e.getValue(), senderSide);
               } else {
                  e.getKey().set(entity, e.getValue());
                  if (!onClient && e.getKey().hasPerms(LogicalSide.SERVER)) {
                     map.put(e.getKey(), e.getValue());
                  }
               }
            }

            if (!onClient && !map.isEmpty()) {
               SHNetworkManager.sendToDimension(new Sync(entity, map, msg.fromSide), entity.level());
            }
         }
      }
   }
}
