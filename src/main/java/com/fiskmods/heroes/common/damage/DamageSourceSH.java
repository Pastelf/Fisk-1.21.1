package com.fiskmods.heroes.common.damage;

import com.fiskmods.heroes.common.damage.type.ExtendedDamage;
import com.fiskmods.heroes.common.damage.type.IExtendedDamage;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

/**
 * Port: a 1.7.10 criava a fonte só com o nome ("fiskheroes." + s); na 1.21 ela aponta para o tipo de dano registrado
 * (data/fiskheroes/damage_type), que tem a mensagem de morte, a exaustão e as tags. Por isso precisa do mundo.
 */
public class DamageSourceSH extends DamageSource implements IExtendedDamage<DamageSourceSH> {
   private final ExtendedDamage extendedDamage = new ExtendedDamage();

   public DamageSourceSH(Level level, String s) {
      super(ModDamageSources.holder(level, s));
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
