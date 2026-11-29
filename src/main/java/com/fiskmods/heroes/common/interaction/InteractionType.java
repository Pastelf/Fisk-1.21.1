package com.fiskmods.heroes.common.interaction;

import com.fiskmods.heroes.common.network.MessageInteraction;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import net.neoforged.fml.LogicalSide;
import net.minecraft.world.entity.player.Player;

public enum InteractionType {
   KEY_PRESS,
   KEY_HOLD,
   KEY_RELEASE,
   RIGHT_CLICK_AIR,
   RIGHT_CLICK_ENTITY,
   RIGHT_CLICK_BLOCK,
   LEFT_CLICK_BLOCK;

   public static final InteractionType[] RIGHT_CLICK = new InteractionType[]{RIGHT_CLICK_AIR, RIGHT_CLICK_ENTITY, RIGHT_CLICK_BLOCK};

   public boolean interact(Player player, boolean queued) {
      return this.interact(player, 0, 0, queued);
   }

   public boolean interact(Player player, int pressTime, int pressIndex, boolean queued) {
      return this.interact(player, new InteractionInfo(this, 0, 0, 0, 0, pressTime, pressIndex), queued);
   }

   public boolean interact(Player player, int x, int y, int z, int side, boolean queued) {
      return this.interact(player, new InteractionInfo(this, x, y, z, side, 0, 0), queued);
   }

   public boolean interact(Player player, InteractionInfo info, boolean queued) {
      boolean flag = false;
      if (player.level().isClientSide) {
         for (Interaction interaction : Interaction.REGISTRY) {
            if (interaction.tryListen(player, player, info, LogicalSide.CLIENT)) {
               if (interaction.syncWithServer()) {
                  SHNetworkManager.sendToServer(new MessageInteraction(player, interaction, info));
               }

               if (queued) {
                  return true;
               }

               flag = true;
            }
         }
      }

      return flag;
   }

   // STUB(port): get(PlayerInteractEvent.Action) sai; na 1.21 cada clique é um evento próprio, e quem traduz os cliques
   // em InteractionType é o handler de cliques da Fase 4.
}
