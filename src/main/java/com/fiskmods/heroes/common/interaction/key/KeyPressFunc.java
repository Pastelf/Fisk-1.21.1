package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import com.fiskmods.heroes.common.network.MessageKeyFuncPress;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import net.neoforged.fml.LogicalSide;
import java.util.Map.Entry;
import java.util.function.Predicate;
import net.minecraft.world.entity.player.Player;

public class KeyPressFunc extends KeyPressBase {
   public KeyPressFunc() {
      this.setPredicate((e, h) -> h != null && !h.getKeyBindFuncs().isEmpty());
   }

   @Override
   public boolean clientRequirements(Player player, Hero hero, InteractionInfo info) {
      for (Entry<String, Predicate<Player>> e : hero.getKeyBindFuncs().entrySet()) {
         if (KeyIndex.isDown(hero.getKey(player, e.getKey()))) {
            return true;
         }
      }

      return false;
   }

   @Override
   public int getKey(Player player, Hero hero) {
      return KeyIndex.NONE;
   }

   @Override
   public void receive(Player sender, Player clientPlayer, InteractionInfo info, LogicalSide side) {
      if (side.isClient()) {
         Hero hero = HeroTracker.get(sender);

         for (Entry<String, Predicate<Player>> e : hero.getKeyBindFuncs().entrySet()) {
            if (KeyIndex.isDown(hero.getKey(sender, e.getKey())) && e.getValue().test(sender)) {
               SHNetworkManager.sendToServer(new MessageKeyFuncPress(sender, e.getKey()));
            }
         }
      }
   }
}
