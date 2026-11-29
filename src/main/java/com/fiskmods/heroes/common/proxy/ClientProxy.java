package com.fiskmods.heroes.common.proxy;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/** Proxy do cliente. Só é carregada a partir do {@code FiskHeroesClient}. */
public class ClientProxy extends CommonProxy {
   @Override
   public Player getPlayer() {
      return Minecraft.getInstance().player;
   }

   @Override
   public boolean isClientPlayer(Entity entity) {
      return entity == this.getPlayer();
   }

   /** Port: era ClientRenderHandler.renderTick; o DeltaTracker da 1.21 já dá o partial tick. */
   @Override
   public float getRenderTick() {
      return Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
   }
}
