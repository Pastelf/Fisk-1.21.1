package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import net.neoforged.fml.LogicalSide;
import net.minecraft.world.entity.player.Player;

public class KeyPressTentacleJab extends KeyPressBase {
   public static final String KEY = "TENTACLE_JAB";
   private final String key;
   private final int type;

   public KeyPressTentacleJab(String key, int type) {
      this.requireModifier(Modifier.TENTACLES);
      this.key = key;
      this.type = type;
   }

   @Override
   public boolean serverRequirements(Player player, Hero hero, InteractionInfo info) {
      // STUB(port): comportamento ainda não portado: depende de entidades/itens da Fase 4.
      return false;
   }

   @Override
   public int getKey(Player player, Hero hero) {
      return hero.getKey(player, this.key);
   }

   @Override
   public void receive(Player sender, Player clientPlayer, InteractionInfo info, LogicalSide side) {
      // STUB(port): comportamento ainda não portado: depende de entidades/itens da Fase 4.
   }

   @Override
   public boolean syncWithServer() {
      return true;
   }
}
