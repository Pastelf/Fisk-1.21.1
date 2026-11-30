package com.fiskmods.heroes.common.damage.type;

import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.util.FiskServerUtils;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;

/**
 * Port: na 1.7.10 as flags (fogo, explosão, mágico, projétil, ignora armadura...) eram campos do DamageSource; na 1.21
 * são tags do DamageType registrado. As fontes do mod sobrescrevem o DamageSource.is(TagKey) com o {@link #is} daqui:
 * fogo, explosão e mágico seguem a fração do ExtendedDamage (como o isFireDamage/isExplosion/isMagicDamage
 * sobrescritos do original), e as outras flags somam as do tipo registrado com as ligadas na instância.
 */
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

   default T inherit(DamageSource source) {
      T t = (T)this;
      if (source.is(DamageTypeTags.BYPASSES_EFFECTS)) {
         t.setDamageIsAbsolute();
      }

      if (source.scalesWithDifficulty()) {
         t.setDifficultyScaled();
      }

      if (source.is(DamageTypeTags.IS_EXPLOSION)) {
         t.setExplosion();
      }

      if (source.is(DamageTypeTags.IS_FIRE)) {
         t.setFireDamage();
      }

      if (FiskServerUtils.isMagicDamage(source)) {
         t.setMagicDamage();
      }

      if (source.is(DamageTypeTags.IS_PROJECTILE)) {
         t.setProjectile();
      }

      if (source.is(DamageTypeTags.BYPASSES_ARMOR)) {
         t.setDamageBypassesArmor();
      }

      if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         t.setDamageAllowedInCreativeMode();
      }

      return t;
   }

   default T inherit(DamageProfile profile) {
      profile.types().forEach(this.getExtendedDamage()::put);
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

   default T setExplosion() {
      this.getExtendedDamage().put(DamageType.EXPLOSION, 1.0F);
      return (T)this;
   }

   default boolean isExplosion() {
      return this.getExtendedDamage().get(DamageType.EXPLOSION) >= 0.5F;
   }

   default T setFireDamage() {
      this.getExtendedDamage().put(DamageType.FIRE, 1.0F);
      return (T)this;
   }

   default boolean isFireDamage() {
      return this.getExtendedDamage().get(DamageType.FIRE) >= 0.5F;
   }

   default T setMagicDamage() {
      this.getExtendedDamage().put(DamageType.MAGIC, 1.0F);
      return (T)this;
   }

   default boolean isMagicDamage() {
      return this.getExtendedDamage().get(DamageType.MAGIC) >= 0.5F;
   }

   // Port: os setters de flag do DamageSource da 1.7.10 viraram tags na instância.
   default T setProjectile() {
      this.getExtendedDamage().addTag(DamageTypeTags.IS_PROJECTILE);
      return (T)this;
   }

   /** Port: o "unblockable" da 1.7.10 ignorava a armadura e o bloqueio. */
   default T setDamageBypassesArmor() {
      this.getExtendedDamage().addTag(DamageTypeTags.BYPASSES_ARMOR);
      this.getExtendedDamage().addTag(DamageTypeTags.BYPASSES_SHIELD);
      return (T)this;
   }

   /** Port: o "absolute" da 1.7.10 ignorava a Resistência e os encantamentos, que é o bypasses_effects da 1.21. */
   default T setDamageIsAbsolute() {
      this.getExtendedDamage().addTag(DamageTypeTags.BYPASSES_EFFECTS);
      return (T)this;
   }

   default T setDamageAllowedInCreativeMode() {
      this.getExtendedDamage().addTag(DamageTypeTags.BYPASSES_INVULNERABILITY);
      return (T)this;
   }

   default T setDifficultyScaled() {
      this.getExtendedDamage().setDifficultyScaled();
      return (T)this;
   }

   /** O DamageSource.is(TagKey) das fontes do mod; {@code base} é o resultado do tipo registrado. */
   static boolean is(IExtendedDamage<?> source, TagKey<net.minecraft.world.damagesource.DamageType> tag, boolean base) {
      if (tag.equals(DamageTypeTags.IS_FIRE)) {
         return source.isFireDamage();
      } else if (tag.equals(DamageTypeTags.IS_EXPLOSION)) {
         return source.isExplosion();
      } else if (tag.equals(DamageTypeTags.WITCH_RESISTANT_TO)) {
         return source.isMagicDamage(); // a bruxa resistia ao isMagicDamage na 1.7.10
      } else {
         return base || source.getExtendedDamage().hasTag(tag);
      }
   }
}
