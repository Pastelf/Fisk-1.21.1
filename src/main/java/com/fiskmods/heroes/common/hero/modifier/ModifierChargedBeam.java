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
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * O raio carregado: segurar a tecla carrega o beam_charge (chargeTime); cheio, o raio dispara por "duration" ticks
 * (beam_shooting), empurrando os alvos, e depois recarrega (cooldownTime).
 * Port: o EffectRenderHandler.addPersistent (só do cliente) passa pelo proxy.
 * STUB(port): o dano (ModDamageSources.PLASMA, zerando a invulnerabilidade a cada 6 ticks) e o Griefing.melt.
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
   public void onShoot(LivingEntity entity, Hero hero, ModifierEntry entry, HitResult mop, List<Entity> targets, float radius, double range, float progress) {
      Vec3 look = entity.getLookAngle();

      for (Entity target : targets) {
         // STUB(port): o dano (ModDamageSources.PLASMA, invulnerableTime = 0 a cada 6 ticks).
         if (!entity.level().isClientSide) {
            float scale = Vars.SCALE.get(entity);
            float f = 0.2F * progress * Mth.sqrt(scale);
            target.setDeltaMovement(target.getDeltaMovement().add(look.x * (double)f, look.y * (double)f + 0.01 * (double)scale, look.z * (double)f));
         }
      }

      // STUB(port): Griefing.melt no bloco atingido (GriefRules.CHARGEDBEAM, 15, 3).
   }
}
