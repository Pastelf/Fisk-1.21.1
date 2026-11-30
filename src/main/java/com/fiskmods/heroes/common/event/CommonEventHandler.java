package com.fiskmods.heroes.common.event;

import com.fiskmods.heroes.common.network.MessageBroadcastState;
import com.fiskmods.heroes.common.network.MessageForceSlow;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import java.util.Collection;
import java.util.HashSet;
import java.util.Map.Entry;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/**
 * Eventos gerais do núcleo.
 * STUB(port): por enquanto só a sincronização do estado dos jogadores; regras, clima, SHMapData etc. entram depois.
 */
public enum CommonEventHandler {
   INSTANCE;

   private final Multimap<ServerPlayer, ServerPlayer> playersToTrack = HashMultimap.create();

   @SubscribeEvent
   public void onStartTracking(PlayerEvent.StartTracking event) {
      if (event.getEntity() instanceof ServerPlayer player && event.getTarget() instanceof ServerPlayer target) {
         this.playersToTrack.put(player, target);
      }
   }

   /**
    * Port: no original o próprio jogador recebia o estado no MessagePlayerJoin (que também sincroniza os heropacks).
    * Aqui ele recebe um MessageBroadcastState ao entrar, renascer e trocar de dimensão.
    */
   @SubscribeEvent
   public void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
      syncSelf(event.getEntity());
      // Port: o forceSlow também ia no MessagePlayerJoin.
      if (event.getEntity() instanceof ServerPlayer player) {
         SHNetworkManager.sendTo(new MessageForceSlow(TickrateHandler.getForceSlow()), player);
      }
   }

   @SubscribeEvent
   public void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
      syncSelf(event.getEntity());
   }

   @SubscribeEvent
   public void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
      syncSelf(event.getEntity());
   }

   private static void syncSelf(net.minecraft.world.entity.player.Player player) {
      if (player instanceof ServerPlayer serverPlayer) {
         SHNetworkManager.sendTo(new MessageBroadcastState(serverPlayer), serverPlayer);
      }
   }

   @SubscribeEvent
   public void onWorldTick(LevelTickEvent.Post event) {
      if (!event.getLevel().isClientSide && !this.playersToTrack.isEmpty()) {
         for (Entry<ServerPlayer, Collection<ServerPlayer>> e : new HashSet<>(this.playersToTrack.asMap().entrySet())) {
            e.getValue().forEach(t -> SHNetworkManager.sendTo(new MessageBroadcastState(t), e.getKey()));
            this.playersToTrack.removeAll(e.getKey());
         }
      }
   }
}
