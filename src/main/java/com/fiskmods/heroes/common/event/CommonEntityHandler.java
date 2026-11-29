package com.fiskmods.heroes.common.event;

import com.fiskmods.heroes.common.data.SHPlayerData;
import com.fiskmods.heroes.common.data.var.DataVar;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Eventos de entidades do núcleo.
 * STUB(port): por enquanto só o tick das DataVars e do SHPlayerData; o resto do onPlayerTick
 * (ganchos, aljava, recuo, recarga, mira...) e os demais eventos entram junto com os sistemas deles.
 */
public enum CommonEntityHandler {
   INSTANCE;

   /** Port: PlayerTickEvent(START). */
   @SubscribeEvent
   public void onPlayerTickPre(PlayerTickEvent.Pre event) {
      DataVar.onUpdate(event.getEntity());
   }

   /** Port: PlayerTickEvent(END). */
   @SubscribeEvent
   public void onPlayerTickPost(PlayerTickEvent.Post event) {
      Player player = event.getEntity();
      SHPlayerData.getData(player).onUpdate();
   }
}
