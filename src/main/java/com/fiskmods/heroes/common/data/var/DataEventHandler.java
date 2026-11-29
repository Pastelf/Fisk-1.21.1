package com.fiskmods.heroes.common.data.var;

import com.fiskmods.heroes.common.data.IDataHolder;
import com.fiskmods.heroes.common.network.MessageData;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import java.util.Collection;
import java.util.HashSet;
import java.util.Map.Entry;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/**
 * Eventos das DataVars para entidades que não são jogadores ({@link IDataHolder}).
 * Port: WorldTickEvent(END) → {@link LevelTickEvent.Post}; LivingUpdateEvent → {@link EntityTickEvent.Pre}.
 */
public enum DataEventHandler {
   INSTANCE;

   private final Multimap<ServerPlayer, Entity> tracking = HashMultimap.create();

   @SubscribeEvent
   public void onStartTracking(PlayerEvent.StartTracking event) {
      if (event.getEntity() instanceof ServerPlayer player && event.getTarget() instanceof IDataHolder) {
         this.tracking.put(player, event.getTarget());
      }
   }

   @SubscribeEvent
   public void onWorldTick(LevelTickEvent.Post event) {
      if (!event.getLevel().isClientSide && !this.tracking.isEmpty()) {
         for (Entry<ServerPlayer, Collection<Entity>> e : new HashSet<>(this.tracking.asMap().entrySet())) {
            e.getValue().forEach(t -> SHNetworkManager.sendTo(new MessageData.Broadcast(t), e.getKey()));
            this.tracking.removeAll(e.getKey());
         }
      }
   }

   @SubscribeEvent
   public void onLivingDeath(LivingDeathEvent event) {
      if (DataVar.isTracking(event.getEntity())) {
         DataVar.onDeath(event.getEntity());
      }
   }

   @SubscribeEvent
   public void onLivingUpdate(EntityTickEvent.Pre event) {
      if (DataVar.isTracking(event.getEntity()) && !(event.getEntity() instanceof Player)) {
         DataVar.onUpdate(event.getEntity());
      }
   }
}
