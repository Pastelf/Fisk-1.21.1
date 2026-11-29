package com.fiskmods.heroes.pack.accessor;

// Port: as flags do DamageSource da 1.7.10 viraram tags de DamageType.
import net.minecraft.tags.DamageTypeTags;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.fiskmods.heroes.common.damage.type.DamageType;
import com.fiskmods.heroes.common.damage.type.DamageTypeRegistry;
import com.fiskmods.heroes.common.damage.type.ExtendedDamage;
import com.fiskmods.heroes.mapper.Accessor;
import com.fiskmods.heroes.pack.accessor.entity.JSEntity;
import net.minecraft.world.damagesource.DamageSource;

@Accessor
public class JSDamageSource {
   private final DamageSource source;

   private JSDamageSource(DamageSource source) {
      this.source = source;
   }

   public static JSDamageSource wrap(DamageSource source) {
      return new JSDamageSource(source);
   }

   @Accessor.Desc("Gets the entity who responsible for dealing this damage, if any.")
   public JSEntity getEntity() {
      return JSEntity.wrap(this.source.getEntity());
   }

   @Accessor.Desc("Gets the name of the damage type.")
   public String name() {
      return this.source.getMsgId();
   }

   @Accessor.Desc("Checks if this damage was dealt by a projectile.")
   public boolean isProjectile() {
      return this.source.is(DamageTypeTags.IS_PROJECTILE);
   }

   @Accessor.Desc("Checks if this damage was explosive (i.e. it has the \"EXPLOSION\" damage type)")
   public boolean isExplosion() {
      return this.source.is(DamageTypeTags.IS_EXPLOSION);
   }

   @Accessor.Desc("Checks if this damage was fire-related (i.e. it has the \"FIRE\" damage type)")
   public boolean isFireDamage() {
      return this.source.is(DamageTypeTags.IS_FIRE);
   }

   @Accessor.Desc("Checks if this damage was magic-related (i.e. it has the \"MAGIC\" damage type)")
   public boolean isMagicDamage() {
      return FiskServerUtils.isMagicDamage(this.source);
   }

   @Accessor.Desc("Checks if this damage cannot be blocked by armor.")
   public boolean isUnblockable() {
      return this.source.is(DamageTypeTags.BYPASSES_ARMOR);
   }

   @Accessor.Desc("Checks if this damage cannot be modified by potion effects or enchantments.")
   public boolean isAbsolute() {
      return this.source.is(DamageTypeTags.BYPASSES_EFFECTS);
   }

   @Accessor.Desc("Checks if this damage can hurt players who are in creative mode, like void damage does.")
   public boolean canHarmInCreative() {
      return this.source.is(DamageTypeTags.IS_PROJECTILE);
   }

   @Accessor.Desc("Checks if this damage cannot be modified by potion effects or enchantments.")
   public boolean isDifficultyScaled() {
      return this.source.scalesWithDifficulty();
   }

   @Accessor.Desc("Checks if this damage was dealt by an attacker indirectly, e.g. from a beam.")
   public boolean isIndirect() {
      return ExtendedDamage.isIndirect(this.source);
   }

   @Accessor.Desc("Checks if this damage can be considered melee damage.")
   public boolean isMelee() {
      return ExtendedDamage.isMelee(this.source);
   }

   @Accessor.ParamNames({"type"})
   @Accessor.ParamDescs({"The damage type"})
   public boolean hasDamageType(String type) {
      ExtendedDamage extended = ExtendedDamage.get(this.source);
      DamageType damageType = DamageTypeRegistry.get(type);
      return extended != null && damageType != null && extended.contains(damageType);
   }

   @Accessor.ParamNames({"type"})
   @Accessor.ParamDescs({"The damage type"})
   public float getDamageFraction(String type) {
      ExtendedDamage extended = ExtendedDamage.get(this.source);
      DamageType damageType = DamageTypeRegistry.get(type);
      return extended != null && damageType != null ? extended.get(damageType) : 0.0F;
   }

   @Override
   public String toString() {
      return this.name();
   }

   @Override
   public boolean equals(Object obj) {
      return obj instanceof String ? ((String)obj).equals(this.name()) : false;
   }
}
