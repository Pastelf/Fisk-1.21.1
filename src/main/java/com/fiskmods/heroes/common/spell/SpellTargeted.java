package com.fiskmods.heroes.common.spell;

import net.minecraft.world.entity.LivingEntity;

public abstract class SpellTargeted extends Spell {
   private LivingEntity target;

   public SpellTargeted(SpellType type, SpellSet set) {
      super(type, set);
   }

   // STUB(port): public abstract void cast(LivingEntity caster, LivingEntity target) volta com o comportamento dos feitiços

   public abstract float getRange(LivingEntity var1);

   // STUB(port): comportamento ainda não portado: canTrigger, onTrigger, collectTarget
}
