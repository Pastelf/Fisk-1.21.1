package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import com.fiskmods.heroes.FiskHeroes;
import net.neoforged.fml.LogicalSide;
import net.minecraft.world.entity.player.Player;

public class KeyPressIntangibility extends KeyPressToggleOptional {
   public KeyPressIntangibility() {
      super(com.fiskmods.heroes.common.hero.modifier.Modifier.INTANGIBILITY, "INTANGIBILITY", Vars.INTANGIBLE);
   }

   @Override
   public void receive(Player sender, Player clientPlayer, InteractionInfo info, LogicalSide side) {
      if (side.isClient()) {
         Vars.INTANGIBLE.set(sender, !Vars.INTANGIBLE.get(sender)).sync();
         FiskHeroes.proxy.reloadRenderers(); // Port: era SHClientUtils.reloadRenderers()
      }
   }
}
