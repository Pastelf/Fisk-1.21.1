package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.util.Phase;
import com.fiskmods.heroes.util.SHHelper;
import java.util.List;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import com.fiskmods.heroes.common.config.GriefRules;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.fiskmods.heroes.util.Griefing;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * O raio carregado: segurar a tecla carrega o beam_charge (chargeTime); cheio, o raio dispara por "duration" ticks
 * (beam_shooting), empurrando os alvos, e depois recarrega (cooldownTime).
 * Port: o EffectRenderHandler.addPersistent (só do cliente) passa pelo proxy.
 * O dano é o PLASMA, zerando a invulnerabilidade dos alvos a cada 6 ticks.
 */
public class ModifierChargedBeam extends Modifier implements IBeamModifier {
   public static final String KEY = "CHARGED_BEAM";

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END) {
         boolean charging = Vars.BEAM_CHARGING.get(entity);
         float charge = Vars.BEAM_CHARGE.get(entity);
         if (enabled) {
            if (entity.level().isClientSide && Vars.BEAM_SHOOTING_TIMER.get(entity) > 0.0F) {
               FiskHeroes.proxy.addPersistentEffect(entity, "CHARGED_BEAM");
            }

            if (charging && charge >= 1.0F) {
               float f = Vars.BEAM_SHOOTING.get(entity);
               if (f < 1.0F) {
                  int duration = entry.get(PowerProperty.DURATION);
                  Vars.BEAM_SHOOTING.set(entity, Math.min(f + 1.0F / (float)duration, 1.0F));
                  this.shoot(entity, hero, entry, Math.min(f * (float)duration / 7.0F, 1.0F));
               } else {
                  charging = false;
                  Vars.BEAM_CHARGING.set(entity, false);
               }
            }

            SHHelper.incr(
               Vars.BEAM_CHARGE,
               entity,
               (float)entry.get(PowerProperty.CHARGE_TIME).intValue(),
               (float)entry.get(PowerProperty.COOLDOWN_TIME).intValue(),
               charging
            );
            if (entity.level().isClientSide && FiskHeroes.proxy.isClientPlayer(entity) && !entry.get(PowerProperty.IS_TOGGLE)) {
               Vars.BEAM_CHARGING.set(entity, charging && hero.isKeyPressed(entity, "CHARGED_BEAM")).sync();
            }
         }

         SHHelper.incr(Vars.BEAM_SHOOTING_TIMER, entity, 4.0F, charging && charge >= 1.0F && Vars.BEAM_SHOOTING.get(entity) < 1.0F);
      }
   }

   @Override
   public String getBeamEffect() {
      return "CHARGED_BEAM";
   }

   @Override
   public void onShoot(LivingEntity entity, Hero hero, ModifierEntry entry, HitResult mop, List<Entity> targets, float radius, double range, float progress) {
      Vec3 look = entity.getLookAngle();

      for (Entity target : targets) {
         if (entity.tickCount % 6 == 0) {
            target.invulnerableTime = 0;
         }

         entry.get(PowerProperty.DAMAGE_PROFILE).apply(target, entity, ModDamageSources.PLASMA, true);
         if (!entity.level().isClientSide) {
            float scale = Vars.SCALE.get(entity);
            float f = 0.2F * progress * Mth.sqrt(scale);
            target.setDeltaMovement(target.getDeltaMovement().add(look.x * (double)f, look.y * (double)f + 0.01 * (double)scale, look.z * (double)f));
         }
      }

      if (mop instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK
         && !entity.level().isClientSide
         && FiskServerUtils.canEntityEdit(entity, hit.getBlockPos(), hit.getDirection(), ItemStack.EMPTY)
         && entry.get(PowerProperty.CAN_DO_GRIEFING)) {
         Griefing.melt(entity.level(), hit, GriefRules.CHARGEDBEAM, 15, 3);
      }
   }
}
