package com.fiskmods.heroes.common.event;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.data.SHPlayerData;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.util.Phase;
import com.fiskmods.heroes.common.data.var.DataVar;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Eventos de entidades do núcleo.
 * STUB(port): por enquanto só o tick das DataVars, do traje e do SHPlayerData; o resto do onPlayerTick
 * (ganchos, aljava, recuo, recarga, mira...) e os demais eventos entram junto com os sistemas deles.
 */
public enum CommonEntityHandler {
   INSTANCE;

   /** Port: PlayerTickEvent(START). */
   @SubscribeEvent
   public void onPlayerTickPre(PlayerTickEvent.Pre event) {
      Player player = event.getEntity();
      DataVar.onUpdate(player);
      // STUB(port): alcance estendido (SHHelper.shouldOverrideReachDistance) e o critério de tick do fabricator.
      FiskHeroes.proxy.tickSuitEntity(player, HeroTracker.iter(player), Phase.START);
   }

   /** Port: PlayerTickEvent(END). */
   @SubscribeEvent
   public void onPlayerTickPost(PlayerTickEvent.Post event) {
      Player player = event.getEntity();
      // STUB(port): ganchos, braço secundário, aljava, bolsa de munição, flecha atual, pouso de super-herói e tamanho
      // do jogador (PlayerSize) vêm antes daqui no original.
      FiskHeroes.proxy.tickSuitEntity(player, HeroTracker.iter(player), Phase.END);
      SHPlayerData.getData(player).onUpdate();
      // STUB(port): recuo, recarga, tiros e mira das armas (Fase 6).
   }
}
