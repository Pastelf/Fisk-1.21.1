package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.Heroes;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import com.fiskmods.heroes.common.interaction.Interaction.TargetPoint;
import net.neoforged.fml.LogicalSide;
import net.minecraft.world.entity.player.Player;

public class KeyPressSpodermen extends KeyPressBase {
   public KeyPressSpodermen() {
      this.setPredicate((e, h) -> h == Heroes.spodermen && Vars.SPODERMEN.get(e));
   }

   public int getKey(Player player, Hero hero) {
      return KeyIndex.ABILITY_1;
   }

   @Override
   public void receive(Player sender, Player clientPlayer, InteractionInfo info, LogicalSide side) {
      if (side.isClient()) {
         // STUB(port): comportamento ainda não portado: tocar o som "spodermen" (proxy.playSound volta com os sons).
      }
   }

   @Override
   public boolean syncWithServer() {
      return true;
   }

   @Override
   public TargetPoint getTargetPoint(Player player, InteractionInfo Info) {
      return TARGET_ALL;
   }
}
