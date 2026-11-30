package com.fiskmods.heroes.common.event;

import com.fiskmods.heroes.common.data.SHServerData;
import com.fiskmods.heroes.common.hero.speedster.SpeedsterHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ServerTickRateManager;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Câmera lenta: quando todos os jogadores estão com a câmera lenta ligada (ou o /forceslow está ativo), o jogo inteiro
 * roda mais devagar.
 *
 * Port: no 1.7.10 o coremod trocava os 50 ms por tick do MinecraftServer.run (CTMinecraftServer) e o cliente mexia no
 * Timer do Minecraft por reflexão. Na 1.21 o tick rate é nativo: o ServerTickRateManager muda o ritmo do servidor e
 * manda o novo valor para os clientes (ClientboundTickingStatePacket), e o timer do cliente segue o do mundo. Então o
 * cliente não calcula mais o próprio ritmo; {@link #clientTickrate} só espelha o do mundo (ClientEventHandler).
 */
public enum TickrateHandler {
   INSTANCE;

   /** Só do cliente: o tick rate do mundo, atualizado no ClientEventHandler. */
   public static float clientTickrate = 20.0F;
   public float forceSlow;
   /** Port: o último valor que este handler pôs no ServerTickRateManager (NaN = nenhum). */
   private float appliedTickrate = Float.NaN;

   public void readFromNBT(CompoundTag nbt) {
      this.forceSlow = nbt.getFloat("ForceSlow");
   }

   public void writeToNBT(CompoundTag nbt) {
      nbt.putFloat("ForceSlow", this.forceSlow);
   }

   @SubscribeEvent
   public void onServerTick(ServerTickEvent.Post event) {
      MinecraftServer server = event.getServer();
      if (this.forceSlow != 0.0F) {
         updateServerTickrate(server, this.tick(false));
         return;
      }

      // Port: o original considerava "todos em câmera lenta" também com o servidor vazio, e um servidor sem ninguém
      // ficava a 4 ticks por segundo. Aqui precisa de pelo menos um jogador.
      boolean flag = server.getPlayerCount() > 0;

      for (ServerLevel world : server.getAllLevels()) {
         if (!SpeedsterHelper.areAllPlayersSlowMotion(world)) {
            flag = false;
            break;
         }
      }

      updateServerTickrate(server, this.tick(flag));
   }

   @SubscribeEvent
   public void onServerStopped(ServerStoppedEvent event) {
      this.forceSlow = 0.0F;
      this.appliedTickrate = Float.NaN;
   }

   private float tick(boolean allSlow) {
      if (this.forceSlow > 1.0F) {
         return 2.0F + 2.0F * (2.0F - this.forceSlow);
      } else if (this.forceSlow != 0.0F) {
         return 4.0F + 16.0F * (1.0F - this.forceSlow);
      } else {
         return allSlow ? 4.0F : 20.0F;
      }
   }

   public static float getForceSlow() {
      return INSTANCE.forceSlow;
   }

   public static void setForceSlow(float amount) {
      INSTANCE.forceSlow = amount;
      SHServerData.markDirty();
   }

   /**
    * Port: só mexe no ServerTickRateManager quando o valor calculado muda. Assim um /tick rate do vanilla continua
    * valendo enquanto ninguém liga ou desliga a câmera lenta (o original reescrevia o ritmo todo tick).
    */
   public static void updateServerTickrate(MinecraftServer server, float tickrate) {
      if (tickrate != INSTANCE.appliedTickrate) {
         ServerTickRateManager manager = server.tickRateManager();
         if (manager.tickrate() != tickrate) {
            manager.setTickRate(tickrate);
         }

         INSTANCE.appliedTickrate = tickrate;
      }
   }
}
