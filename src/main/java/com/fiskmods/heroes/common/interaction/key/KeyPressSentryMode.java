package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import com.fiskmods.heroes.common.interaction.Interaction.TargetPoint;
import net.neoforged.fml.LogicalSide;
import net.minecraft.world.entity.player.Player;

public class KeyPressSentryMode extends KeyPressBase {
   public static final String KEY = "SENTRY_MODE";

   public KeyPressSentryMode() {
      this.requireModifier(Modifier.SENTRY_MODE);
   }

   @Override
   public boolean serverRequirements(Player player, Hero hero, InteractionInfo info) {
      return Rule.ALLOW_SENTRYMODE.get(player, hero);
   }

   @Override
   public int getKey(Player player, Hero hero) {
      return hero.getKey(player, "SENTRY_MODE");
   }

   @Override
   public void receive(Player sender, Player clientPlayer, InteractionInfo info, LogicalSide side) {
      boolean isSuitOpen = Vars.SUIT_OPEN.get(sender);
      int suitOpenTimer = Vars.SUIT_OPEN_TIMER.get(sender);
      if (Vars.MASK_OPEN.get(sender)) {
         if (side.isClient()) {
            HeroTracker.get(sender).onToggleMask(sender, false);
         }

         Vars.MASK_OPEN.set(sender, false);
      }

      if (!isSuitOpen && suitOpenTimer == 0) {
         Vars.SUIT_OPEN.set(sender, true);
      } else if (isSuitOpen && suitOpenTimer == 5) {
         Vars.SUIT_OPEN.set(sender, false);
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
