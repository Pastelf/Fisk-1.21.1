package com.fiskmods.heroes.common.interaction;

import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.google.common.collect.ImmutableList;
import net.neoforged.fml.LogicalSide;
import java.util.function.BiPredicate;
import net.minecraft.world.entity.player.Player;

public abstract class InteractionBase extends Interaction {
   protected final ImmutableList<InteractionType> reqTypes;
   protected BiPredicate<Player, Hero> predicate = (e, h) -> h != null;

   public InteractionBase(InteractionType... types) {
      // Port: ImmutableList.builder() sem o tipo explícito era artefato do decompilador (inferia Object).
      this.reqTypes = ImmutableList.copyOf(types);
   }

   public InteractionBase() {
      this(InteractionType.RIGHT_CLICK_AIR);
   }

   public void setPredicate(BiPredicate<Player, Hero> pred) {
      this.predicate = pred;
   }

   public void requireModifier(Modifier modifier) {
      this.predicate = this.predicate.and((e, h) -> h != null && h.hasEnabledModifier(e, modifier));
   }

   @Override
   public boolean listen(Player sender, Player clientPlayer, InteractionInfo info, LogicalSide side) {
      if (!this.reqTypes.contains(info.type)) {
         return false;
      } else {
         Hero hero = HeroTracker.get(sender);
         if (!this.predicate.test(sender, hero)) {
            return false;
         } else {
            return side.isClient() && sender == clientPlayer && !this.clientRequirements(sender, hero, info)
               ? false
               : this.serverRequirements(sender, hero, info);
         }
      }
   }

   public abstract boolean serverRequirements(Player var1, Hero var2, InteractionInfo var3);

   public abstract boolean clientRequirements(Player var1, Hero var2, InteractionInfo var3);
}
