package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.interaction.InteractionBase;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import com.fiskmods.heroes.common.interaction.InteractionType;
import net.minecraft.world.entity.player.Player;

public abstract class KeyPressBase extends InteractionBase {
   public KeyPressBase(InteractionType... types) {
      super(types);
   }

   public KeyPressBase() {
      this(InteractionType.KEY_PRESS);
   }

   @Override
   public boolean syncWithServer() {
      return false;
   }

   @Override
   public boolean serverRequirements(Player player, Hero hero, InteractionInfo info) {
      return true;
   }

   @Override
   public boolean clientRequirements(Player player, Hero hero, InteractionInfo info) {
      return KeyIndex.isDown(this.getKey(player, hero));
   }

   /** Port: devolve um índice de {@link KeyIndex} em vez da KeyBinding do cliente. */
   public abstract int getKey(Player var1, Hero var2);
}
