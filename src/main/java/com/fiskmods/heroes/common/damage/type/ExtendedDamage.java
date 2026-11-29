package com.fiskmods.heroes.common.damage.type;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.world.damagesource.DamageSource;

public class ExtendedDamage {
   private final Map<DamageType, Float> map = new HashMap<>();
   private boolean indirect;
   private boolean melee;

   public Set<DamageType> getDamageTypes() {
      return this.map.keySet();
   }

   public boolean contains(DamageType type) {
      return this.map.containsKey(type);
   }

   public void clear() {
      this.map.clear();
   }

   public void put(DamageType type, float fraction) {
      this.map.put(type, fraction);
   }

   public float get(DamageType type) {
      return this.map.getOrDefault(type, 0.0F);
   }

   public void setIndirect() {
      this.indirect = true;
   }

   public boolean isIndirect() {
      return this.indirect;
   }

   public void setMelee() {
      this.melee = true;
   }

   public boolean isMelee() {
      return this.melee;
   }

   public static boolean isIndirect(DamageSource source) {
      return source instanceof IExtendedDamage && ((IExtendedDamage)source).isIndirect();
   }

   public static boolean isMelee(DamageSource source) {
      return source instanceof IExtendedDamage && ((IExtendedDamage)source).isMelee();
   }

   public static ExtendedDamage get(DamageSource source) {
      return source instanceof IExtendedDamage ? ((IExtendedDamage)source).getExtendedDamage() : null;
   }
}
