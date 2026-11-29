package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import net.neoforged.fml.LogicalSide;
import net.minecraft.world.entity.player.Player;

public class KeyPressChargedBeam extends KeyPressBase {
   public KeyPressChargedBeam() {
      this.requireModifier(Modifier.CHARGED_BEAM);
   }

   @Override
   public boolean clientRequirements(Player player, Hero hero, InteractionInfo info) {
      return (
            Vars.BEAM_CHARGING.get(player) && hero.getEnabledModifier(player, Modifier.CHARGED_BEAM, PowerProperty.IS_TOGGLE.isValue(true)) != null
               || !Vars.BEAM_CHARGING.get(player) && Vars.BEAM_CHARGE.get(player) == 0.0F
         )
         && super.clientRequirements(player, hero, info);
   }

   @Override
   public int getKey(Player player, Hero hero) {
      return hero.getKey(player, "CHARGED_BEAM");
   }

   @Override
   public void receive(Player sender, Player clientPlayer, InteractionInfo info, LogicalSide side) {
      if (side.isClient()) {
         Hero hero = HeroTracker.get(sender);
         if (hero != null && hero.getEnabledModifier(sender, Modifier.CHARGED_BEAM, PowerProperty.IS_TOGGLE.isValue(true)) != null) {
            Vars.BEAM_CHARGING.set(sender, !Vars.BEAM_CHARGING.get(sender)).sync();
         } else {
            Vars.BEAM_CHARGING.set(sender, true).sync();
         }
      }
   }
}
