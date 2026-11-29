package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import com.fiskmods.heroes.common.interaction.Interaction.TargetPoint;
import net.neoforged.fml.LogicalSide;
import net.minecraft.world.entity.player.Player;

public class KeyPressMiniaturizeSuit extends KeyPressBase {
   public static final String KEY = "MINIATURIZE_SUIT";

   public KeyPressMiniaturizeSuit() {
      this.setPredicate((e, h) -> h != null && h.getKeyBinding("MINIATURIZE_SUIT") > 0);
   }

   @Override
   public boolean serverRequirements(Player player, Hero hero, InteractionInfo info) {
      return player.getMainHandItem().isEmpty(); // Port: mão vazia era null
   }

   @Override
   public int getKey(Player player, Hero hero) {
      return hero.getKey(player, "MINIATURIZE_SUIT");
   }

   @Override
   public void receive(Player sender, Player clientPlayer, InteractionInfo info, LogicalSide side) {
      // STUB(port): comportamento ainda não portado: depende de entidades/efeitos da Fase 4.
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
