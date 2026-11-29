package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import net.neoforged.fml.LogicalSide;
import net.minecraft.world.entity.player.Player;

public class KeyPressShapeShift extends KeyPressBase {
   public static final String KEY = "SHAPE_SHIFT";

   public KeyPressShapeShift() {
      this.requireModifier(Modifier.SHAPE_SHIFTING);
   }

   @Override
   public int getKey(Player player, Hero hero) {
      return hero.getKey(player, "SHAPE_SHIFT");
   }

   @Override
   public void receive(Player sender, Player clientPlayer, InteractionInfo info, LogicalSide side) {
      if (side.isClient()) {
         // STUB(port): comportamento ainda não portado: abrir o GuiShapeShift (id 1 do antigo GuiHandler).
      }
   }
}
