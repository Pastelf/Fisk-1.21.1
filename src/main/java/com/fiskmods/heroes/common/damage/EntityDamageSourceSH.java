package com.fiskmods.heroes.common.damage;

import com.fiskmods.heroes.common.damage.type.ExtendedDamage;
import com.fiskmods.heroes.common.damage.type.IExtendedDamage;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

/** Port: o EntityDamageSource da 1.7.10 virou o DamageSource com a entidade direta e a causadora iguais. */
public class EntityDamageSourceSH extends DamageSource implements IExtendedDamage<EntityDamageSourceSH> {
   private final ExtendedDamage extendedDamage = new ExtendedDamage();

   public EntityDamageSourceSH(String s, Entity entity) {
      super(ModDamageSources.holder(entity.level(), s), entity);
   }

   @Override
   public ExtendedDamage getExtendedDamage() {
      return this.extendedDamage;
   }

   // Port: no lugar dos isExplosion/isFireDamage/isMagicDamage sobrescritos (ver IExtendedDamage.is).
   @Override
   public boolean is(TagKey<net.minecraft.world.damagesource.DamageType> tag) {
      return IExtendedDamage.is(this, tag, super.is(tag));
   }

   @Override
   public boolean scalesWithDifficulty() {
      return this.extendedDamage.isDifficultyScaled() || super.scalesWithDifficulty();
   }
}
