package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import net.neoforged.fml.LogicalSide;
import net.minecraft.world.entity.player.Player;

public class KeyPressToggle extends KeyPressBase {
   private final String key;
   private final DataVar<Boolean> data;

   public KeyPressToggle(Modifier modifier, String key, DataVar<Boolean> data) {
      this.key = key;
      this.data = data;
      this.requireModifier(modifier);
   }

   @Override
   public int getKey(Player player, Hero hero) {
      return hero.getKey(player, this.key);
   }

   @Override
   public void receive(Player sender, Player clientPlayer, InteractionInfo info, LogicalSide side) {
      if (side.isClient()) {
         this.data.set(sender, !this.data.get(sender)).sync();
      }
   }
}
