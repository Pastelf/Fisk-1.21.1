package com.fiskmods.heroes.common.event.hero;

import com.fiskmods.heroes.common.hero.HeroTracker;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.EventPriority;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.fiskmods.heroes.common.predicate.SHPredicates;
import com.fiskmods.heroes.common.hero.power.prop.Leaping;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.entity.attribute.ArmorAttribute;
import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.asm.ASMHooks;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.data.SHEntityData;
import com.fiskmods.heroes.common.data.type.CooldownContainer;
import com.fiskmods.heroes.common.data.type.SplitShort;
import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.attribute.SHAttributes;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.speedster.SpeedsterHelper;
import com.fiskmods.heroes.common.network.MessageOnGround;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import com.fiskmods.heroes.common.shield.Shield;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.util.Phase;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

public enum CommonSuitHandler {
   INSTANCE;

   public static void tick(LivingEntity entity, HeroIteration iter, Phase phase) {
      if (phase == Phase.END) {
         SHEntityData data = SHEntityData.getData(entity);
         Hero hero = iter != null ? iter.hero : null;
         short shieldCooldown = Vars.SHIELD_COOLDOWN.get(entity);
         if (shieldCooldown > 0) {
            Vars.SHIELD_COOLDOWN.set(entity, --shieldCooldown);
         } else {
            // STUB(port): ShieldHelper/ShieldInfo (o escudo empunhado) entram com os itens; sem escudo o original usava
            // o Shield.DEFAULT, sem esperar o recoveryDelay.
            float f = Vars.SHIELD_DAMAGE.get(entity);
            if (f > 0.0F) {
               Shield shield = Shield.DEFAULT;
               Vars.SHIELD_DAMAGE.set(entity, Math.max(f - shield.regeneration / 20.0F, 0.0F));
            }
         }

         short webShoot = Vars.TICKS_SINCE_WEBSHOOT.get(entity);
         int webShootL = SplitShort.LEFT.get(webShoot);
         int webShootR = SplitShort.RIGHT.get(webShoot);
         if (webShootL < 255) {
            webShootL++;
         }

         if (webShootR < 255) {
            webShootR++;
         }

         Vars.TICKS_SINCE_WEBSHOOT.set(entity, SplitShort.bake(webShootL, webShootR).shortValue());
         if (entity.isSprinting()) {
            Vars.SPEED_SPRINTING.set(entity, true);
            Vars.TICKS_SINCE_SPRINTING.set(entity, (short)0);
         } else if (Vars.TICKS_SINCE_SPRINTING.get(entity) > 4) {
            Vars.SPEED_SPRINTING.set(entity, false);
         }

         float scale = Vars.SCALE.get(entity);
         float defScale = SHHelper.getDefaultScale(entity, hero);
         boolean flag = true;
         if (!Modifier.SIZE_MANIPULATION.test(entity, iter)) {
            double w = (double)(entity.getBbWidth() / scale * defScale);
            double h = (double)(entity.getBbHeight() / scale * defScale);
            w = (w - (double)entity.getBbWidth()) / 2.0;
            AABB aabb = entity.getBoundingBox().inflate(w, 0.0, w).expandTowards(0.0, Math.max(h - (double)entity.getBbHeight(), 0.0), 0.0);
            // Port: era WorldHelper.getCollidingBoundingBoxes(entity, aabb).isEmpty().
            if (entity.level().noCollision(entity, aabb)) {
               scale = defScale;
               Vars.SCALE.set(entity, Float.valueOf(defScale));
            } else {
               flag = false;
            }
         }

         if (entity instanceof Player) {
            Player player = (Player)entity;
            int qrTicks = Rule.TICKS_QRTIMER.get(player, hero);
            if (qrTicks < 0) {
               Vars.QR_TIMER.set(player, 0.0F);
            } else {
               // STUB(port): o Reino Quântico (ModDimensions.QUANTUM_REALM_ID e SHHelper.setInQuantumRealm) entra com as
               // dimensões do mod (Fase 6). O timer já conta como no original; ao encher, por enquanto só volta o tamanho.
               SHHelper.incr(Vars.QR_TIMER, player, (float)qrTicks, flag && scale < defScale);
               if (Vars.QR_TIMER.get(player) >= 1.0F) {
                  Vars.SIZE_STATE.set(player, (byte)1);
               }
            }
         }

         if (hero != null) {
            handleMaskOpen(entity, iter);
            SHHelper.incr(Vars.HORIZONTAL_BOW_TIMER, entity, 5.0F, Vars.HORIZONTAL_BOW.get(entity));
            SHHelper.incr(Vars.HAT_TIP, entity, 50.0F, false);
            SHHelper.incr(Vars.MASK_OPEN_TIMER2, entity, (float)iter.maskToggleTicks, Vars.MASK_OPEN.get(entity));
            SHHelper.incr(Vars.AIMED_TIMER, entity, 10.0F, Vars.AIMING_TIMER.get(entity) >= 1.0F);
            SHHelper.incr(Vars.WEB_AIM_RIGHT_TIMER, entity, 3.0F, 6.0F, webShootR < 14);
            SHHelper.incr(Vars.WEB_AIM_LEFT_TIMER, entity, 3.0F, 6.0F, webShootL < 14);
            // STUB(port): os ramos do FiskTag (armas novas e partida ativa) ficam de fora com o FiskTag; sem ele o
            // original caía sempre aqui.
            SHHelper.incr(Vars.AIMING_TIMER, entity, 4.0F, Vars.AIMING.get(entity));

            hero.onUpdate(entity, phase);
         }

         SpeedsterHelper.updateEntity(entity, iter);
         CooldownContainer.getInstance(entity).tick(entity, iter);
         if (data.prevHero != hero) {
            if (data.prevHero != null) {
               data.prevHero.onRemoved(entity);
               DataVar.onRemoveSuit(entity);
            } else if (!entity.level().isClientSide) {
               SHNetworkManager.sendToDimension(new MessageOnGround(entity), entity.level());
            }

            data.prevHero = hero;
         }

         if (entity.getHealth() > entity.getMaxHealth()) {
            entity.setHealth(entity.getMaxHealth());
         }
      } else {
         if (!entity.level().isClientSide) {
            SHAttributes.applyModifiers(entity);
         }

         if (iter != null) {
            iter.hero.onUpdate(entity, phase);
         }

         boolean onGround = Vars.PREV_ON_GROUND.get(entity);
         Vars.PREV_ON_GROUND.set(entity, entity.onGround());
         if (!entity.level().isClientSide && onGround != entity.onGround() && iter != null) {
            SHNetworkManager.sendToDimension(new MessageOnGround(entity), entity.level());
         }
      }
   }

   private static void handleMaskOpen(LivingEntity entity, HeroIteration iter) {
      byte maskOpenTimer = Vars.MASK_OPEN_TIMER.get(entity);
      boolean isMaskOpen = Vars.MASK_OPEN.get(entity);
      if (maskOpenTimer < iter.maskToggleTicks && isMaskOpen) {
         Vars.MASK_OPEN_TIMER.incr(entity, (byte)1);
      } else if (maskOpenTimer > 0 && !isMaskOpen) {
         Vars.MASK_OPEN_TIMER.incr(entity, (byte)-1);
      }
   }

   /**
    * Port: o LivingAttackEvent (cancelar o dano) e o LivingHurtEvent (mudar o valor) da 1.7.10 viraram o
    * LivingIncomingDamageEvent da NeoForge, que vem antes da armadura. As três etapas do original continuam na mesma
    * ordem, pela prioridade dos handlers.
    */
   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public void onLivingAttackFirst(LivingIncomingDamageEvent event) {
      if (event.getSource().getEntity() instanceof LivingEntity attacker) {
         HeroIteration iter = HeroTracker.iter(attacker);
         if (iter != null && FiskServerUtils.isMeleeDamage(event.getSource())) {
            boolean flag = Vars.SHIELD_BLOCKING.get(attacker) || Vars.SHADOWFORM.get(attacker);
            if (!flag
               && (
                  Vars.INTANGIBLE.get(attacker) && SHPredicates.ABSOLUTE_INTANGIBILITY.test(attacker, iter) && Modifier.INTANGIBILITY.isActive(attacker)
                     || SHHelper.hasLeftClickKey(attacker, iter.hero)
               )) {
               flag = true;
            }

            if (flag) {
               event.setCanceled(true);
            }
            // STUB(port): mobs com traje (Homem de Ferro, hologramas) refaziam o golpe com SHHelper.attackEntityMelee e os
            // DamageSources do mod (IExtendedDamage); voltam com essas entidades.
         }
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGH)
   public void onLivingAttack(LivingIncomingDamageEvent event) {
      LivingEntity entity = event.getEntity();
      Hero hero = HeroTracker.get(entity);
      if (hero != null && !hero.canTakeDamage(entity, FiskServerUtils.getAttacker(event.getSource()), event.getSource(), event.getAmount())) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public void onLivingHurt(LivingIncomingDamageEvent event) {
      LivingEntity target = event.getEntity();
      LivingEntity attacker = FiskServerUtils.getAttacker(event.getSource());
      float originalAmount = event.getAmount();
      float amount = originalAmount;
      if (attacker != null) {
         Hero heroA = HeroTracker.get(attacker);
         if (heroA != null) {
            boolean flag = FiskServerUtils.isMeleeDamage(event.getSource());
            float knockback = 0.0F;
            if (flag) {
               float i = SHHelper.getKnockback(attacker, target, event.getSource());
               amount = SHHelper.scaleMeleeDamage(attacker, heroA, target, event.getSource(), amount);
               if (attacker.isSprinting()) {
                  i++;
                  if (Vars.SPEEDING.get(attacker)) {
                     i += Vars.SPEED.get(attacker);
                  }
               }
               // STUB(port): com um gancho (EntityGrapplingHook) preso no alvo, +4 de empurrão e +25% de dano.

               knockback = ArmorAttribute.KNOCKBACK.get(attacker, heroA, i);
            }

            amount = heroA.damageDealt(attacker, target, event.getSource(), amount, originalAmount);
            if (flag) {
               if (knockback != 0.0F) {
                  target.push(
                     (double)(-Mth.sin(attacker.getYRot() * (float) Math.PI / 180.0F) * knockback) * 0.5,
                     0.0,
                     (double)(Mth.cos(attacker.getYRot() * (float) Math.PI / 180.0F) * knockback) * 0.5
                  );
               }

               // Port: o original refazia o crítico (×1,5 caindo) porque sobrescrevia o dano do vanilla; aqui o crítico
               // do vanilla já está no valor (ver SHHelper.scaleMeleeDamage).

               if (!attacker.level().isClientSide) {
                  heroA.dispatchSoundAtEntity(attacker, SoundTrigger.PUNCH);
               }
            }
         }
      }

      if (HeroTracker.isTracking(target)) {
         Hero heroT = HeroTracker.get(target);
         float mult = SHHelper.getDamageMult(target, event.getSource());
         if (heroT != null) {
            amount = heroT.damageTaken(target, attacker, event.getSource(), amount, originalAmount);
            if (!target.level().isClientSide) {
               heroT.dispatchSoundAtEntity(target, SoundTrigger.HURT);
            }
         }

         if (mult > 0.0F) {
            if (heroT != null) {
               mult = 1.0F - heroT.damageReduction(target, event.getSource(), 1.0F - mult);
            }

            amount *= mult;
         }

         if (amount > 0.0F) {
            Vars.TIME_SINCE_DAMAGED.set(target, (short)0).sync();
            if (Vars.LIGHTSOUT.get(target)) {
               Vars.LIGHTSOUT_TIMER.set(target, Float.valueOf(0.0F)).sync();
            }
         }
      }

      if (amount != originalAmount) {
         event.setAmount(amount);
      }
   }

   @SubscribeEvent
   public void onLivingJump(LivingEvent.LivingJumpEvent event) {
      LivingEntity entity = event.getEntity();
      if (HeroTracker.isTracking(entity)) {
         HeroIteration iter = HeroTracker.iter(entity);
         float scale = ASMHooks.getStrengthScale(entity);
         if (iter != null) {
            ModifierEntry e;
            if (entity.isSprinting() && (e = iter.hero.getEnabledModifier(entity, Modifier.LEAPING)) != null) {
               Leaping leaping = e.get(PowerProperty.LEAP_AMOUNT);
               // Port: moveFlying(strafe, forward, f) virou moveRelative(f, (strafe, 0, forward)).
               entity.moveRelative(leaping.getForward() * scale, new Vec3((double)entity.xxa, 0.0, (double)entity.zza));
               entity.setDeltaMovement(entity.getDeltaMovement().add(0.0, (double)(leaping.getUp() * scale), 0.0));
               if (!entity.level().isClientSide) {
                  e.dispatchSoundAtEntity(entity, SoundTrigger.LEAP);
               }
            }

            entity.setDeltaMovement(entity.getDeltaMovement().add(0.0, 0.15 * (double)(ArmorAttribute.JUMP_HEIGHT.get(entity, iter.hero, 1.0F) - 1.0F), 0.0));
         }

         entity.setDeltaMovement(entity.getDeltaMovement().add(0.0, 0.185 * (double)(scale - 1.0F), 0.0));
         // STUB(port): o pulo durante o balanço na teia (animação SWING_LEAP e MessagePlayAnimation) volta com a teia.
         if (iter != null && !entity.level().isClientSide) {
            iter.hero.dispatchSoundAtEntity(entity, SoundTrigger.JUMP);
         }
      }
   }

   @SubscribeEvent
   public void onLivingFall(LivingFallEvent event) {
      LivingEntity entity = event.getEntity();
      if (HeroTracker.isTracking(entity)) {
         Hero hero = HeroTracker.get(entity);
         if (hero != null && hero.hasEnabledModifier(entity, Modifier.FLIGHT)) {
            event.setCanceled(true);
            return;
         }

         float distance = ArmorAttribute.FALL_RESISTANCE.get(entity, hero, event.getDistance());
         float scale = Vars.SCALE.get(entity);
         if (scale > 1.0F) {
            distance /= scale;
         }

         event.setDistance(distance);
         if (!entity.level().isClientSide) {
            // Port: era hero == Heroes.deadpool_xmen.
            if (distance > 0.0F && entity instanceof Player && hero != null && "fiskheroes:deadpool_xmen".equals(hero.getName())) {
               Vars.SUPERHERO_LANDING.set(entity, true);
            }

            if (hero != null) {
               hero.dispatchSoundAtEntity(entity, SoundTrigger.LAND);
            }
         }
      }
   }
}
