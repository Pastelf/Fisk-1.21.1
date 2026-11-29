package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import com.fiskmods.heroes.common.interaction.Interaction.TargetPoint;
import net.neoforged.fml.LogicalSide;
import net.minecraft.world.entity.player.Player;

public class KeyPressReload extends KeyPressBase {
   public static final String KEY = "GUN_RELOAD";

   @Override
   public boolean serverRequirements(Player player, Hero hero, InteractionInfo info) {
      // STUB(port): comportamento ainda não portado: depende de entidades/itens da Fase 4.
      return false;
   }

   @Override
   public int getKey(Player player, Hero hero) {
      return hero.getKey(player, "GUN_RELOAD");
   }

   @Override
   public void receive(Player sender, Player clientPlayer, InteractionInfo info, LogicalSide side) {
      // STUB(port): comportamento ainda não portado: depende de entidades/itens da Fase 4.
   }

   @Override
   public boolean syncWithServer() {
      return true;
   }

   @Override
   public TargetPoint getTargetPoint(Player player, InteractionInfo Info) {
      return TARGET_NONE;
   }
}
