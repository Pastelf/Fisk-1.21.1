package com.fiskmods.heroes.util;

import com.fiskmods.heroes.client.render.Lightning;
import java.util.Random;
import net.minecraft.world.phys.Vec3;
import com.fiskmods.heroes.common.entity.attribute.SHAttributes;
import com.fiskmods.heroes.common.entity.attribute.ArmorAttribute;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.damagesource.DamageSource;
import com.google.common.base.Strings;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.ItemHeroArmor;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/**
 * Utilitários gerais do núcleo.
 * STUB(port): só os métodos que o sistema de DataVars usa; o resto (cerca de 650 linhas) entra aos poucos.
 */
public class SHHelper {
   /** Armadura na ordem das peças do traje: capacete, peitoral, calça, botas. */
   public static ItemStack[] getEquipment(LivingEntity entity) {
      return new ItemStack[]{
         entity.getItemBySlot(EquipmentSlot.HEAD), entity.getItemBySlot(EquipmentSlot.CHEST), entity.getItemBySlot(EquipmentSlot.LEGS), entity.getItemBySlot(EquipmentSlot.FEET)
      };
   }

   public static ItemStack[] getEquipment(Container inventory, int slotOffset) {
      return new ItemStack[]{
         inventory.getItem(slotOffset), inventory.getItem(slotOffset + 1), inventory.getItem(slotOffset + 2), inventory.getItem(slotOffset + 3)
      };
   }

   public static void incr(DataVar<Float> data, Entity entity, float ticksIncr, float ticksDecr, boolean incr, boolean decr) {
      float f = data.get(entity);
      if (incr && f < 1.0F) {
         data.incr(entity, 1.0F / ticksIncr);
      } else if (decr && f > 0.0F) {
         data.incr(entity, -1.0F / ticksDecr);
      }

      data.clamp(entity, 0.0F, 1.0F);
   }

   public static void incr(DataVar<Float> data, Entity entity, float ticks, boolean incr, boolean decr) {
      incr(data, entity, ticks, ticks, incr, decr);
   }

   public static void incr(DataVar<Float> data, Entity entity, float ticksIncr, float ticksDecr, boolean condition) {
      incr(data, entity, ticksIncr, ticksDecr, condition, !condition);
   }

   public static void incr(DataVar<Float> data, Entity entity, float ticks, boolean condition) {
      incr(data, entity, ticks, ticks, condition);
   }

   public static boolean hasMaskToggle(Entity entity, HeroIteration iter) {
      return iter != null && !iter.disableMask && entity instanceof LivingEntity && iter.hero.hasProperty((LivingEntity)entity, Hero.Property.MASK_TOGGLE);
   }

   public static void dispatchSound(LivingEntity entity, SoundTrigger trigger, Modifier... modifiers) {
      if (entity.level().isClientSide) {
         Hero hero = HeroTracker.get(entity);
         if (hero != null) {
            if (modifiers.length == 1) {
               hero.dispatchSound(entity, trigger, modifiers[0]);
            } else {
               hero.dispatchSound(entity, trigger, modifiers);
            }
         }
      }
   }

   public static boolean shouldStayInvisible(LivingEntity entity) {
      return entity.hasEffect(MobEffects.INVISIBILITY) || StatusEffect.has(entity, StatEffect.STEALTH) || Vars.INVISIBLE.get(entity) || Vars.SHADOWFORM.get(entity);
   }

   public static ItemStack[] getEquippedWeapons(LivingEntity entity, Hero hero) {
      ItemStack stack = HeroTracker.getHeroCore(entity, hero);
      return stack != null ? ItemHeroArmor.getWeapons(stack) : null;
   }

   /** Port: a mão vazia era null na 1.7.10; aqui é ItemStack.EMPTY. */
   public static boolean canEquipWeapon(LivingEntity entity, Hero hero) {
      ItemStack[] weapons = getEquippedWeapons(entity, hero);
      if (weapons != null && weapons.length > 0 && !hero.getWeaponStacks().isEmpty()) {
         ItemStack held = entity.getMainHandItem();
         if (hero.getWeaponStacks().size() == 1) {
            return weapons[0] != null ? held.isEmpty() : !held.isEmpty() && hero.getWeaponStacks().isValid(0, held);
         } else {
            return held.isEmpty() || hero.isValidWeapon(held);
         }
      } else {
         return false;
      }
   }

   public static float getDefaultScale(LivingEntity entity, Hero hero) {
      if (hero != null) {
         float defScale = hero.getDefaultScale(entity);
         if (hero.hasEnabledModifier(entity, Modifier.SHAPE_SHIFTING)) {
            float f = Vars.SHAPE_SHIFT_TIMER.get(entity);
            String disguise = Vars.DISGUISE.get(entity);
            String from = Vars.SHAPE_SHIFTING_FROM.get(entity);
            String to = Vars.SHAPE_SHIFTING_TO.get(entity);
            if (Strings.isNullOrEmpty(from) && Strings.isNullOrEmpty(to) && Strings.isNullOrEmpty(disguise)) {
               return defScale;
            } else if (!Strings.isNullOrEmpty(from) && !Strings.isNullOrEmpty(to)) {
               return 1.0F;
            } else {
               if (!Strings.isNullOrEmpty(from) && Strings.isNullOrEmpty(to)) {
                  f = 1.0F - f;
               }

               return FiskMath.lerp(1.0F, defScale, f);
            }
         } else {
            return defScale;
         }
      } else {
         return 1.0F;
      }
   }

   public static float getDamageMult(LivingEntity entity, DamageSource source) {
      Hero hero = HeroTracker.get(entity);
      if (hero == null) {
         return 1.0F;
      } else {
         float f = SHAttributes.getArmorProtection(entity, hero);
         // Port: comparava os DamageSources fixos da 1.7.10 (onFire, lava, magic) e o tipo "indirectMagic".
         if (!source.is(DamageTypes.INDIRECT_MAGIC)) {
            if (!source.is(DamageTypes.ON_FIRE) && !source.is(DamageTypes.LAVA) && !source.is(DamageTypes.MAGIC)) {
               if (source.is(DamageTypeTags.BYPASSES_ARMOR)) {
                  return 1.0F;
               }
            } else {
               f *= 0.5F;
            }
         }

         return 1.0F - f;
      }
   }

   public static boolean hasLeftClickKey(LivingEntity entity, Hero hero) {
      return hero != null
         && hero.hasKeyBinding(-1)
         && hero.getKeyBindsMatching(-1)
            .stream()
            .anyMatch(key -> hero.isKeyBindEnabled(entity, key) && (!"AIM".equals(key) || hero.getFuncBoolean(entity, "canAim", true)));
   }

   /** Port: era EnchantmentHelper.getKnockbackModifier (o nível de Repulsão da arma). */
   public static float getKnockback(LivingEntity attacker, Entity target, DamageSource source) {
      if (attacker.level() instanceof ServerLevel level) {
         return EnchantmentHelper.modifyKnockback(level, attacker.getMainHandItem(), target, source, 0.0F);
      }
      return 0.0F;
   }

   /**
    * O dano do golpe com o traje (soco ou arma), como no original. Port: na 1.21 Força e Fraqueza já estão no atributo
    * ATTACK_DAMAGE (+3 por nível, −4); o original desfazia o ×(1 + 1,3·nível) da 1.7.10 e aplicava ×(1 + 0,5·nível).
    * Aqui a conta do traje é feita sem os efeitos e eles voltam somados, como o vanilla da 1.21 faz.
    */
   public static float calculateItemDamage(LivingEntity attacker, Hero hero, Entity target, DamageSource source) {
      ItemStack heldItem = attacker.getMainHandItem();
      float damage = (float)attacker.getAttributeValue(Attributes.ATTACK_DAMAGE);
      float effects = 0.0F;
      MobEffectInstance strength = attacker.getEffect(MobEffects.DAMAGE_BOOST);
      if (strength != null) {
         effects += 3.0F * (float)(strength.getAmplifier() + 1);
      }

      if (attacker.hasEffect(MobEffects.WEAKNESS)) {
         effects -= 4.0F;
      }

      damage -= effects;
      if (target instanceof LivingEntity && attacker.level() instanceof ServerLevel level) {
         damage += (EnchantmentHelper.modifyDamage(level, heldItem, target, source, damage) - damage) / 2.0F;
      }

      if (hero != null) {
         if (FiskServerUtils.isWeapon(heldItem)) {
            float f = ArmorAttribute.WEAPON_DAMAGE.get(attacker, hero, damage) - damage;
            boolean flag = !heldItem.isEmpty() && hero.getEquipmentStacks().stream().anyMatch(t -> t.getItem() == heldItem.getItem());
            if (f > 0.0F && !flag || f < 0.0F && flag) {
               f /= 2.0F;
            }

            damage += f;
         } else {
            damage = ArmorAttribute.PUNCH_DAMAGE.get(attacker, hero, damage);
         }
      }

      return damage + effects;
   }

   /**
    * Port: o original trocava o dano do golpe pelo calculateItemDamage. Na 1.21 o golpe do vanilla já vem com a recarga
    * do ataque, o crítico e a varredura aplicados; então o valor do vanilla é multiplicado pela razão entre o dano do
    * traje e o dano normal (atributo + encantamento), e essas mecânicas da 1.21 continuam valendo.
    */
   public static float scaleMeleeDamage(LivingEntity attacker, Hero hero, Entity target, DamageSource source, float amount) {
      float vanilla = (float)attacker.getAttributeValue(Attributes.ATTACK_DAMAGE);
      if (target instanceof LivingEntity && attacker.level() instanceof ServerLevel level) {
         vanilla = EnchantmentHelper.modifyDamage(level, attacker.getMainHandItem(), target, source, vanilla);
      }

      if (vanilla <= 0.0F) {
         return amount;
      }

      return amount * calculateItemDamage(attacker, hero, target, source) / vanilla;
   }

   public static float getStepDownHeight(Entity entity) {
      return Vars.SPEEDING.get(entity) ? (float)Vars.SPEED.get(entity).byteValue() : 0.0F;
   }

   public static Lightning createLightning(Vec3 color, long seed, float length, float scale) {
      Random rand = new Random();
      if (seed != 0L) {
         rand.setSeed(seed);
      }

      Lightning lightning = new Lightning(rand.nextFloat() * length, scale, color)
         .setRotation(rand.nextFloat() * 360.0F, rand.nextFloat() * 360.0F, rand.nextFloat() * 360.0F);
      branchLightning(lightning, rand, length, scale, 0);
      return lightning;
   }

   private static void branchLightning(Lightning parent, Random rand, float length, float scale, int branch) {
      Lightning lightning = new Lightning(rand.nextFloat() * length, scale)
         .setRotation(rand.nextFloat() * rand.nextFloat() * 90.0F, rand.nextFloat() * rand.nextFloat() * 90.0F, rand.nextFloat() * rand.nextFloat() * 90.0F);
      parent.addChild(lightning);
      if (branch < 10 && rand.nextDouble() < 1.0 - (double)branch * 0.1) {
         branchLightning(lightning, rand, length, scale, ++branch);
      }

      if (rand.nextDouble() < 0.1) {
         branchLightning(parent, rand, length, scale, 7);
      }
   }

   /**
    * Port: o BlockStack da 1.7.10 (bloco + metadata) virou o BlockState padrão do bloco que a fornalha devolve; as
    * receitas de fundição da 1.21 vêm do RecipeManager do mundo.
    */
   public static net.minecraft.world.level.block.state.BlockState getSmeltingResult(net.minecraft.world.level.Level level, net.minecraft.world.level.block.state.BlockState state) {
      ItemStack input = new ItemStack(state.getBlock());
      if (input.isEmpty()) {
         return null;
      }

      return level.getRecipeManager()
         .getRecipeFor(net.minecraft.world.item.crafting.RecipeType.SMELTING, new net.minecraft.world.item.crafting.SingleRecipeInput(input), level)
         .map(t -> t.value().getResultItem(level.registryAccess()))
         .filter(t -> t.getItem() instanceof net.minecraft.world.item.BlockItem)
         .map(t -> ((net.minecraft.world.item.BlockItem)t.getItem()).getBlock().defaultBlockState())
         .orElse(null);
   }

   /** STUB(port): o original também acendia a flecha-gancho (EntityGrappleArrow, Fase 6). */
   public static boolean ignite(Entity entity, int seconds) {
      if (seconds <= 0 || !(entity instanceof LivingEntity)) {
         return false;
      } else {
         entity.igniteForSeconds((float)seconds);
         return true;
      }
   }

   /**
    * A batida do voo: contra a parede fere e pode parar o voo, contra os mobs fere e empurra os que estão em volta.
    * Port: os sons de queda viraram os SoundEvents da 1.21, e o maxHurtResistantTime são os 20 ticks fixos.
    */
   public static void doFlightCollision(LivingEntity entity, Hero hero, com.fiskmods.heroes.common.hero.power.ModifierEntry e, DataVar<Boolean> var, double vel) {
      if (!entity.level().isClientSide && !entity.noPhysics) {
         com.fiskmods.heroes.common.hero.power.prop.Collision c = com.fiskmods.heroes.common.hero.power.PowerProperty.COLLISION.getOr(e, com.fiskmods.heroes.common.hero.power.prop.Collision.GLIDING);
         if (c.any()) {
            Vec3 motion = entity.getDeltaMovement();
            double newVel = motion.length();
            double acceleration = vel - newVel;
            boolean flag = true;
            if (entity.horizontalCollision) {
               float f = (float)(acceleration * 10.0 - 3.0);
               if (f > 0.0F) {
                  if (c.blocksDamage) {
                     entity.playSound(f > 4.0F ? net.minecraft.sounds.SoundEvents.PLAYER_BIG_FALL : net.minecraft.sounds.SoundEvents.PLAYER_SMALL_FALL, 1.0F, 1.0F);
                     entity.hurt(com.fiskmods.heroes.common.damage.ModDamageSources.FLY_INTO_WALL.apply(entity.level()), f);
                  }

                  if (c.blocksStop) {
                     flag = false;
                     var.set(entity, false).sync();
                  }

                  if (e != null) {
                     e.dispatchSoundAtEntity(entity, SoundTrigger.IMPACT_BLOCK);
                  }
               }
            }

            float damage;
            if (flag && c.entitiesDamage && (damage = (float)newVel * 5.0F - 2.0F) > 0.0F) {
               net.minecraft.world.phys.AABB aabb = entity.getBoundingBox().inflate((double)entity.getBbWidth(), 0.0, (double)entity.getBbWidth());
               java.util.List<LivingEntity> list = entity.level().getEntitiesOfClass(LivingEntity.class, aabb);
               damage = ArmorAttribute.IMPACT_DAMAGE.get(entity, hero, damage);
               float knockback = com.fiskmods.heroes.common.hero.power.PowerProperty.KNOCKBACK.getOr(e, 0.75F);
               flag = false;

               for (LivingEntity target : list) {
                  if (target != entity && target.hurt(com.fiskmods.heroes.common.damage.ModDamageSources.COLLISION.apply(entity), damage)) {
                     if (knockback > 0.0F) {
                        target.setDeltaMovement(target.getDeltaMovement().add(motion.x * (double)knockback, motion.y * (double)knockback + 0.1, motion.z * (double)knockback));
                        target.hasImpulse = true;
                     }

                     flag = true;
                  }
               }

               if (flag) {
                  entity.invulnerableTime = 20;
                  entity.fallDistance = 0.0F;
                  if (c.entitiesStop) {
                     var.set(entity, false).sync();
                  }

                  if (e != null) {
                     e.dispatchSoundAtEntity(entity, SoundTrigger.IMPACT_ENTITY);
                  }
               }
            }
         }
      }
   }
}
