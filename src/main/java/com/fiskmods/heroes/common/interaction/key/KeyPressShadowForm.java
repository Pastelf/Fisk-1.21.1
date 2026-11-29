package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import com.fiskmods.heroes.FiskHeroes;
import net.neoforged.fml.LogicalSide;
import net.minecraft.world.entity.player.Player;

public class KeyPressShadowForm extends KeyPressToggleOptional {
   public KeyPressShadowForm() {
      super(com.fiskmods.heroes.common.hero.modifier.Modifier.SHADOWFORM, "SHADOWFORM", Vars.SHADOWFORM);
   }

   @Override
   public boolean serverRequirements(Player player, Hero hero, InteractionInfo info) {
      float f = Vars.SHADOWFORM_TIMER.get(player);
      return f == 0.0F || f == 1.0F;
   }

   @Override
   public void receive(Player sender, Player clientPlayer, InteractionInfo info, LogicalSide side) {
      if (side.isClient()) {
         Vars.SHADOWFORM.set(sender, !Vars.SHADOWFORM.get(sender)).sync();
         FiskHeroes.proxy.reloadRenderers(); // Port: era SHClientUtils.reloadRenderers()
      }
   }
}
