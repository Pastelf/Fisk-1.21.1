package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import net.minecraft.world.entity.player.Player;

public class KeyPressToggleOptional extends KeyPressToggle {
   private Modifier Modifier;

   public KeyPressToggleOptional(Modifier modifier, String key, DataVar<Boolean> data) {
      super(modifier, key, data);
      this.Modifier = modifier;
   }

   @Override
   public boolean clientRequirements(Player player, Hero hero, InteractionInfo info) {
      return super.clientRequirements(player, hero, info) && hero.getEnabledModifier(player, this.Modifier, PowerProperty.IS_TOGGLE.isValue(true)) != null;
   }
}
