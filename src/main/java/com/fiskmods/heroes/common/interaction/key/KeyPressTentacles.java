package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import net.neoforged.fml.LogicalSide;
import net.minecraft.world.entity.player.Player;

public class KeyPressTentacles extends KeyPressBase {
   public static final String KEY = "TENTACLES";

   public KeyPressTentacles() {
      this.requireModifier(Modifier.TENTACLES);
   }

   @Override
   public boolean serverRequirements(Player player, Hero hero, InteractionInfo info) {
      return Vars.TENTACLE_EXTEND_TIMER.get(player) == (float)(Vars.TENTACLES.get(player) == null ? 0 : 1);
   }

   @Override
   public int getKey(Player player, Hero hero) {
      return hero.getKey(player, "TENTACLES");
   }

   @Override
   public void receive(Player sender, Player clientPlayer, InteractionInfo info, LogicalSide side) {
      // STUB(port): comportamento ainda não portado: depende de entidades/efeitos da Fase 4.
   }

   @Override
   public boolean syncWithServer() {
      return true;
   }
}
