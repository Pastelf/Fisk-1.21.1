package com.fiskmods.heroes.common.damage.type;

import net.minecraft.world.damagesource.DamageSource;

public interface IExtendedDamage<T extends DamageSource & IExtendedDamage<T>> {
   ExtendedDamage getExtendedDamage();

   default T put(DamageType type, float fraction) {
      this.getExtendedDamage().put(type, fraction);
      return (T)this;
   }

   default T put(DamageType type1, float fraction1, DamageType type2, float fraction2) {
      this.getExtendedDamage().put(type1, fraction1);
      this.getExtendedDamage().put(type2, fraction2);
      return (T)this;
   }

   default T setIndirect() {
      this.getExtendedDamage().setIndirect();
      return (T)this;
   }

   default boolean isIndirect() {
      return this.getExtendedDamage().isIndirect();
   }

   default T setMelee() {
      this.getExtendedDamage().setMelee();
      return (T)this;
   }

   default boolean isMelee() {
      return this.getExtendedDamage().isMelee();
   }

   // STUB(port): comportamento ainda não portado: inherit, setExplosion, isExplosion, setFireDamage, isFireDamage, setMagicDamage, isMagicDamage
}
