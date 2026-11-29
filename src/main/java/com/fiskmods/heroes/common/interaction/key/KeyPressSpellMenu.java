package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import net.neoforged.fml.LogicalSide;
import net.minecraft.world.entity.player.Player;

public class KeyPressSpellMenu extends KeyPressBase {
   public KeyPressSpellMenu() {
      this.requireModifier(Modifier.SPELLCASTING);
   }

   @Override
   public int getKey(Player player, Hero hero) {
      return hero.getKey(player, "SPELL_MENU");
   }

   @Override
   public void receive(Player sender, Player clientPlayer, InteractionInfo info, LogicalSide side) {
      if (side.isClient()) {
         this.openMenu(sender);
      }
   }

   private void openMenu(Player sender) {
      // STUB(port): comportamento ainda não portado: abrir o GuiSpellMenu.
   }
}
