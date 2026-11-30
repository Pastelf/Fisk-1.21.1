package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.util.Phase;
import com.fiskmods.heroes.util.SHHelper;
import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.HitResult;

/**
 * A projeção de energia: como a visão de calor, com o energy_projection_timer.
 * Port: o EffectRenderHandler.addPersistent (só do cliente) passa pelo proxy.
 * STUB(port): o dano (ModDamageSources.ENERGY, zerando a invulnerabilidade a cada 4 ticks) e o Griefing.melt.
 */
public class ModifierEnergyProjection extends Modifier implements IBeamModifier {
   public static final String KEY = "ENERGY_PROJECTION";

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END) {
         boolean flag = Vars.ENERGY_PROJECTION.get(entity);
         if (enabled) {
            if (entity.level().isClientSide && Vars.ENERGY_PROJECTION_TIMER.get(entity) > 0.0F) {
               FiskHeroes.proxy.addPersistentEffect(entity, "ENERGY_PROJ");
            }

            if (flag) {
               this.shoot(entity, hero, entry, 1.0F);
            }

            if (entity.level().isClientSide && FiskHeroes.proxy.isClientPlayer(entity) && !entry.get(PowerProperty.IS_TOGGLE)) {
               Vars.ENERGY_PROJECTION.set(entity, hero.isKeyPressed(entity, "ENERGY_PROJECTION")).sync();
            }
         }

         SHHelper.incr(Vars.ENERGY_PROJECTION_TIMER, entity, 4.0F, flag);
      }
   }

   @Override
   public void onShoot(LivingEntity entity, Hero hero, ModifierEntry entry, HitResult mop, List<Entity> targets, float radius, double range, float progress) {
      // STUB(port): dano nos alvos (ModDamageSources.ENERGY, invulnerableTime = 0 a cada 4 ticks) e Griefing.melt
      // (GriefRules.ENERGYPROJ, 7, 3).
   }
}
