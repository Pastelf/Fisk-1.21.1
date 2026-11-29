package com.fiskmods.heroes.common.hero.modifier;

import java.util.function.Predicate;
import net.minecraft.world.entity.Entity;

public class ModifierIcon {
   public final Predicate<Entity> predicate;
   public final int x;
   public final int y;

   public ModifierIcon(Predicate<Entity> predicate, int x, int y) {
      this.predicate = predicate;
      this.x = x;
      this.y = y;
   }
}
