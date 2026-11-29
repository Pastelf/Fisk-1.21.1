package com.fiskmods.heroes.common.event.hero;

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

   // STUB(port): comportamento ainda não portado: onLivingAttackFirst, onLivingAttack, onLivingHurt, onLivingJump e
   // onLivingFall (dano, pulo e queda: camada 3 da Fase 4)
}
