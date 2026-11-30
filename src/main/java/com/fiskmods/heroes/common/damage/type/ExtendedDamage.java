package com.fiskmods.heroes.common.damage.type;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;

public class ExtendedDamage {
   private final Map<DamageType, Float> map = new HashMap<>();
   // Port: as flags que o DamageSource da 1.7.10 guardava na instância (projétil, ignora armadura, absoluto, criativo)
   // viraram tags de DamageType na 1.21. As que o código liga em cada fonte ficam aqui e somam às do tipo registrado.
   private final Set<TagKey<net.minecraft.world.damagesource.DamageType>> tags = new HashSet<>();
   private boolean indirect;
   private boolean melee;
   private boolean difficultyScaled;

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

   public void addTag(TagKey<net.minecraft.world.damagesource.DamageType> tag) {
      this.tags.add(tag);
   }

   public boolean hasTag(TagKey<net.minecraft.world.damagesource.DamageType> tag) {
      return this.tags.contains(tag);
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

   public void setDifficultyScaled() {
      this.difficultyScaled = true;
   }

   public boolean isDifficultyScaled() {
      return this.difficultyScaled;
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
