package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import net.neoforged.fml.LogicalSide;
import net.minecraft.world.entity.player.Player;

public class KeyPressMaskOpen extends KeyPressBase {
   @Override
   public boolean serverRequirements(Player player, Hero hero, InteractionInfo info) {
      return Vars.SUIT_OPEN_TIMER.get(player) == 0 && hero.hasProperty(player, Hero.Property.MASK_TOGGLE);
   }

   public int getKey(Player player, Hero hero) {
      return KeyIndex.MASK;
   }

   @Override
   public void receive(Player sender, Player clientPlayer, InteractionInfo info, LogicalSide side) {
      if (side.isClient()) {
         HeroIteration iter = HeroTracker.iter(sender);
         if (iter != null && !iter.disableMask) {
            boolean flag = Vars.MASK_OPEN.get(sender);
            int timer = Vars.MASK_OPEN_TIMER.get(sender);
            if (flag ? timer >= iter.maskToggleTicks : timer == 0) {
               Vars.MASK_OPEN.set(sender, !flag).sync();
            }
         }
      }
   }
}
