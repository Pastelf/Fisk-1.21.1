package com.fiskmods.heroes.common.entity.attribute;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.asm.ASMHooks;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.speedster.SpeedsterHelper;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class SHAttributes {
   // Port: os UUIDs fixos dos modificadores viraram ResourceLocations.
   public static final ResourceLocation UUID_SPEEDSTER_MOD = FiskHeroes.id("speedster");
   private static final ResourceLocation UUID_HEALTH_MOD = FiskHeroes.id("scale_health");
   private static final ResourceLocation UUID_TREADMILL_MOD = FiskHeroes.id("treadmill");
   private static final ResourceLocation UUID_SCALE_MOD = FiskHeroes.id("scale_speed");
   private static final ResourceLocation UUID_STEP_HEIGHT_MOD = FiskHeroes.id("step_height");
   /** O passo padrão da 1.7.10; na 1.21 é 0.6 (o valor base do atributo STEP_HEIGHT). */
   private static final float LEGACY_STEP_HEIGHT = 0.5F;

   /**
    * Port: na 1.7.10 a altura do passo era o campo entity.stepHeight, que o original mudava à mão. Aqui as contas do
    * original continuam valendo sobre o valor antigo (0.5) e a diferença vira um modificador no atributo STEP_HEIGHT.
    */
   public static void applyModifiers(LivingEntity entity) {
      AttributeInstance speedAttribute = entity.getAttribute(Attributes.MOVEMENT_SPEED);
      AttributeInstance healthAttribute = entity.getAttribute(Attributes.MAX_HEALTH);
      AttributeInstance stepAttribute = entity.getAttribute(Attributes.STEP_HEIGHT);
      if (speedAttribute == null || healthAttribute == null || stepAttribute == null) {
         return;
      }

      float stepHeight = LEGACY_STEP_HEIGHT;
      float scale;
      if ((scale = Vars.SCALE.get(entity)) > 1.0F) {
         applyModifier(healthAttribute, UUID_HEALTH_MOD, Math.pow((double)scale, 0.3333333333333333) - 1.0, 1);
         stepHeight = scale * 0.5F;
      } else {
         removeModifier(healthAttribute, UUID_HEALTH_MOD);
      }

      if (Vars.SPEEDING.get(entity)) {
         applyModifier(
            speedAttribute,
            UUID_SPEEDSTER_MOD,
            Vars.SPEED.get(entity) < 1 ? 0.0 : 0.0049467960817423 * (double)(SpeedsterHelper.getPlayerTopSpeed(entity) - 20.0F),
            0
         );
         stepHeight = 1.0F;
      } else {
         removeModifier(speedAttribute, UUID_SPEEDSTER_MOD);
      }

      if (entity instanceof Player player) {
         if (SpeedsterHelper.isOnTreadmill(player)) {
            applyModifier(speedAttribute, UUID_TREADMILL_MOD, -1.0, 1);
         } else {
            removeModifier(speedAttribute, UUID_TREADMILL_MOD);
         }
      }

      float strengthScale = ASMHooks.getStrengthScale(entity);
      if (strengthScale != 1.0F) {
         applyModifier(speedAttribute, UUID_SCALE_MOD, (double)(strengthScale - 1.0F), 1);
      } else {
         removeModifier(speedAttribute, UUID_SCALE_MOD);
      }

      // Port: o original aplicava os modificadores do traje direto no atributo do passo e depois sobrescrevia o
      // stepHeight com wrapper.getValue(stepHeight). Aqui o STEP_HEIGHT do traje só entra nessa conta.
      AttributeInstance[] instances = new AttributeInstance[]{speedAttribute, speedAttribute, healthAttribute};
      ArmorAttribute[] attributes = new ArmorAttribute[]{ArmorAttribute.BASE_SPEED, ArmorAttribute.SPRINT_SPEED, ArmorAttribute.MAX_HEALTH};
      Hero hero = HeroTracker.get(entity);

      for (int i = 0; i < attributes.length; i++) {
         ArmorAttribute attribute = attributes[i];
         List<ResourceLocation> list = new ArrayList<>();
         if (attribute != ArmorAttribute.SPRINT_SPEED || entity.isSprinting()) {
            AttributeWrapper wrapper = getAttribute(entity, hero, attribute);
            if (wrapper != null) {
               for (AttributePair mod : wrapper.getModifiers()) {
                  ResourceLocation id = attribute.createUUID(entity, mod);
                  applyModifier(instances[i], id, mod.amount, mod.operation);
                  list.add(id);
               }
            }
         }

         attribute.clean(entity, instances[i], list);
      }

      AttributeWrapper stepWrapper = getAttribute(entity, hero, ArmorAttribute.STEP_HEIGHT);
      if (stepWrapper != null) {
         stepHeight = stepWrapper.getValue(stepHeight);
      }

      if (stepHeight != LEGACY_STEP_HEIGHT) {
         applyModifier(stepAttribute, UUID_STEP_HEIGHT_MOD, (double)(stepHeight - LEGACY_STEP_HEIGHT), 0);
      } else {
         removeModifier(stepAttribute, UUID_STEP_HEIGHT_MOD);
      }
      // Port: o MessageUpdateStepHeight não é mais preciso; o atributo já é sincronizado com o cliente.
   }

   /** Port: as operações numéricas da 1.7.10 (0, 1, 2) viram as do AttributeModifier.Operation, na mesma ordem. */
   public static AttributeModifier.Operation operation(int operation) {
      return switch (operation) {
         case 1 -> AttributeModifier.Operation.ADD_MULTIPLIED_BASE;
         case 2 -> AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL;
         default -> AttributeModifier.Operation.ADD_VALUE;
      };
   }

   public static boolean applyModifier(AttributeInstance instance, ResourceLocation id, double amount, int operation) {
      AttributeModifier modifier = instance.getModifier(id);
      if (modifier == null) {
         // Port: setSaved(false) virou modificador transitório (não vai para o NBT).
         instance.addTransientModifier(new AttributeModifier(id, amount, operation(operation)));
         return true;
      } else {
         return (modifier.amount() != amount || modifier.operation() != operation(operation)) && removeModifier(instance, id)
            ? applyModifier(instance, id, amount, operation)
            : false;
      }
   }

   public static boolean removeModifier(AttributeInstance instance, ResourceLocation id) {
      if (instance.getModifier(id) != null) {
         instance.removeModifier(id);
         return true;
      } else {
         return false;
      }
   }

   public static AttributeWrapper getAttribute(LivingEntity entity, Hero hero, ArmorAttribute attribute) {
      if (hero != null) {
         AttributeWrapper wrapper = new AttributeWrapper(attribute);
         hero.getAttributeProfile(entity).get(attribute).forEach(wrapper::apply);
         return wrapper.isEmpty() ? null : wrapper;
      } else {
         return null;
      }
   }

   public static float getArmorProtection(LivingEntity entity, Hero hero) {
      if (hero == null) {
         return 0.0F;
      } else {
         AttributeWrapper wrapper = getAttribute(entity, hero, ArmorAttribute.DAMAGE_REDUCTION);
         if (wrapper == null) {
            return 0.0F;
         } else {
            float amount = wrapper.getValue(1.0F) - 1.0F;
            if (Rule.DURABILITY_SCALED_PROT.get(entity, hero)) {
               float durability = 0.0F;

               for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD}) {
                  ItemStack stack = entity.getItemBySlot(slot);
                  if (!stack.isEmpty() && stack.getMaxDamage() > 0) {
                     durability += (float)(stack.getMaxDamage() - stack.getDamageValue()) / (float)stack.getMaxDamage();
                  }
               }

               amount *= durability / (float)hero.getPiecesToSet();
            }

            return Math.min(amount, 1.0F);
         }
      }
   }

   public static double getModifier(LivingEntity entity, ArmorAttribute attribute, double baseValue) {
      return getModifier(entity, HeroTracker.get(entity), attribute, baseValue);
   }

   public static double getModifier(LivingEntity entity, Hero hero, ArmorAttribute attribute, double baseValue) {
      AttributeWrapper wrapper = getAttribute(entity, hero, attribute);
      if (wrapper != null) {
         double result = wrapper.getValue(baseValue);
         return attribute.isAdditive() ? result : baseValue * 2.0 - result;
      } else {
         return baseValue;
      }
   }

   public static float getModifier(LivingEntity entity, ArmorAttribute attribute, float baseValue) {
      return getModifier(entity, HeroTracker.get(entity), attribute, baseValue);
   }

   public static float getModifier(LivingEntity entity, Hero hero, ArmorAttribute attribute, float baseValue) {
      return (float)getModifier(entity, hero, attribute, (double)baseValue);
   }
}
