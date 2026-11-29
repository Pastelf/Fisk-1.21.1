package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.data.var.Vars;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.phys.AABB;

public class ModifierSuperSpeed extends Modifier {
   public static final String KEY = "SUPER_SPEED";
   public static boolean speedChanged;
   private static List<AABB> collidingBoundingBoxes = new ArrayList<>();

   public ModifierSuperSpeed() {
      this.setIcon(new ModifierIcon(t -> Vars.SPEEDING.get(t), 1, 0));
   }

   // STUB(port): comportamento ainda não portado: onScrollWheel, canTakeDamage, isActive, moveEntityStepDown, getCollidingBoundingBoxes
}
