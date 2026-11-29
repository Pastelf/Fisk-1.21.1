package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.interaction.InteractionBase;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import com.fiskmods.heroes.common.interaction.InteractionType;
import net.minecraft.world.entity.player.Player;

public abstract class KeyReleaseBase extends InteractionBase {
   public KeyReleaseBase(InteractionType... types) {
      super(types);
   }

   public KeyReleaseBase() {
      this(InteractionType.KEY_RELEASE);
   }

   @Override
   public boolean syncWithServer() {
      return false;
   }

   @Override
   public boolean serverRequirements(Player player, Hero hero, InteractionInfo info) {
      return true;
   }

   /** Port: o original comparava o keyIndex da SHKeyBinding com o pressIndex; aqui os dois já são índices. */
   @Override
   public boolean clientRequirements(Player player, Hero hero, InteractionInfo info) {
      int key = this.getKey(player, hero);
      return key >= 0 && key == info.pressIndex;
   }

   /** Port: devolve um índice de {@link KeyIndex} em vez da KeyBinding do cliente. */
   public abstract int getKey(Player var1, Hero var2);
}
