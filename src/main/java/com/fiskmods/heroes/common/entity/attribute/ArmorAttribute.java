package com.fiskmods.heroes.common.entity.attribute;

import com.fiskmods.heroes.common.hero.augment.AugmentFunc;
import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.hero.Hero;
import com.google.common.collect.ImmutableList;
import java.util.HashMap;
import java.util.List;
import java.util.Map.Entry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import java.util.Map;
import java.util.UUID;
import net.minecraft.world.entity.LivingEntity;

/**
 * Atributos de traje (dano do soco, velocidade base, alcance...).
 * Port: no 1.7.10 cada um era um IAttribute, mas só servia de nome; o valor vem do perfil de atributos do herói
 * (SHAttributes.getModifier). Os que mexem em atributos do vanilla (velocidade, passo, vida) viram
 * AttributeModifiers no SHAttributes.applyModifiers. Os UUIDs dos modificadores viraram ResourceLocations.
 */
public enum ArmorAttribute {
   DAMAGE_REDUCTION("damageReduction", true, 0, AugmentFunc.builder().set(1, (d, l) -> 1.0 - (1.0 - d) / (1.0 + (double)l.intValue() * 0.1)).create(1)),
   BASE_SPEED_LEVELS("baseSpeedLevels", true, 4, AugmentFunc.builder().set(0, 0.6).create(0)),
   PUNCH_DAMAGE("punchDamage", true, 3, AugmentFunc.builder().set(0, 1.0).set(1, 0.2).create(0)),
   WEAPON_DAMAGE("weaponDamage", true, 2, AugmentFunc.builder().set(0, 0.5).set(1, 0.1).create(0)),
   IMPACT_DAMAGE("impactDamage", true, 15, AugmentFunc.builder().set(0, 1.0).set(1, 0.1).create(1)),
   ARROW_DAMAGE("arrowDamage", true, 7, AugmentFunc.builder().set(0, 1.0).set(1, 0.1).create(1)),
   BOW_DRAWBACK("bowDrawback", false, 6, AugmentFunc.builder().set(1, 0.05).create(1)),
   REACH_DISTANCE("reachDistance", true, 16, AugmentFunc.builder().set(0, 0.5).set(1, 0.1).create(0)),
   BASE_SPEED("baseSpeed", true, 11, AugmentFunc.builder().set(1, 0.1).create(1)),
   JUMP_HEIGHT("jumpHeight", true, 5, AugmentFunc.builder().set(0, 0.5).set(1, 0.2).create(0)),
   FALL_RESISTANCE("fallResistance", false, 1, AugmentFunc.builder().set(0, 1.0).create(0)),
   KNOCKBACK("knockback", true, 8, AugmentFunc.builder().set(0, 0.5).set(1, 0.2).create(0)),
   MAX_HEALTH("maxHealth", true, 9, AugmentFunc.builder().set(0, 1.0).set(1, 0.1).create(0)),
   SPRINT_SPEED("sprintSpeed", true, 10, AugmentFunc.builder().set(1, 0.1).create(1)),
   // Port: o original também voltava entity.stepHeight para 0.5 no reset; aqui o passo é o atributo STEP_HEIGHT, que
   // volta sozinho quando o modificador sai.
   STEP_HEIGHT("stepHeight", true, 12, AugmentFunc.builder().set(0, 0.2).create(0)),
   FISKTAG_HEALTH("fisktag.health", true, 9, AugmentFunc.EMPTY),
   FISKTAG_ARMOR("fisktag.armor", true, 0, AugmentFunc.EMPTY);

   private final Map<UUID, Map<AttributePair, ResourceLocation>> globalUUIDs = new HashMap<>();
   private final String unlocalizedName;
   private final boolean isAdditive;
   public final AugmentFunc augmentFunc;
   public final int iconIndex;

   private ArmorAttribute(String name, boolean additive, int index, AugmentFunc func) {
      this.unlocalizedName = "armor." + name;
      this.isAdditive = additive;
      this.iconIndex = index;
      this.augmentFunc = func;
      if (name == null) {
         throw new IllegalArgumentException("Name cannot be null!");
      }
   }

   public String getAttributeUnlocalizedName() {
      return this.unlocalizedName;
   }

   public double getDefaultValue() {
      return 0.0;
   }

   public boolean getShouldWatch() {
      return false;
   }

   public double clampValue(double value) {
      return value;
   }

   public boolean isAdditive() {
      return this.isAdditive;
   }

   public static ArmorAttribute get(String key) {
      try {
         return valueOf(key);
      } catch (IllegalArgumentException var2) {
         return null;
      }
   }

   public void clean(LivingEntity entity, AttributeInstance instance, List<ResourceLocation> validated) {
      Map<AttributePair, ResourceLocation> map = this.getGlobalUUIDs(entity);
      Map<AttributePair, ResourceLocation> map1 = new HashMap<>(map);

      for (Entry<AttributePair, ResourceLocation> e : ImmutableList.copyOf(map.entrySet())) {
         ResourceLocation id = e.getValue();
         if (!validated.contains(id) && instance.getModifier(id) != null) {
            this.reset(entity, instance, id);
            map1.remove(e.getKey());
         }
      }

      if (map1.size() < map.size()) {
         map.clear();
         map.putAll(map1);
      }
   }

   public void reset(LivingEntity entity, AttributeInstance instance, ResourceLocation id) {
      SHAttributes.removeModifier(instance, id);
   }

   public Map<AttributePair, ResourceLocation> getGlobalUUIDs(LivingEntity entity) {
      return this.globalUUIDs.computeIfAbsent(entity.getUUID(), k -> new HashMap<>());
   }

   /** Era createUUID: um id novo por par (valor, operação) e por entidade. */
   public ResourceLocation createUUID(LivingEntity entity, AttributePair pair) {
      return this.getGlobalUUIDs(entity).computeIfAbsent(pair, k -> FiskHeroes.id("armor/" + this.name().toLowerCase() + "/" + UUID.randomUUID()));
   }

   public ResourceLocation createUUID(LivingEntity entity, double amount, int operation) {
      return this.createUUID(entity, new AttributePair(amount, operation));
   }

   public double get(LivingEntity entity, double baseValue) {
      return SHAttributes.getModifier(entity, this, baseValue);
   }

   public float get(LivingEntity entity, float baseValue) {
      return SHAttributes.getModifier(entity, this, baseValue);
   }

   public double get(LivingEntity entity, Hero hero, double baseValue) {
      return SHAttributes.getModifier(entity, hero, this, baseValue);
   }

   public float get(LivingEntity entity, Hero hero, float baseValue) {
      return SHAttributes.getModifier(entity, hero, this, baseValue);
   }
}
