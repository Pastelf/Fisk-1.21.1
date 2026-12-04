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
import com.fiskmods.heroes.common.config.GriefRules;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.fiskmods.heroes.util.Griefing;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * A projeção de energia: como a visão de calor, com o energy_projection_timer.
 * Port: o EffectRenderHandler.addPersistent (só do cliente) passa pelo proxy.
 * O dano é o ENERGY, zerando a invulnerabilidade dos alvos a cada 4 ticks.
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
   public String getBeamEffect() {
      return "ENERGY_PROJ";
   }

   @Override
   public void onShoot(LivingEntity entity, Hero hero, ModifierEntry entry, HitResult mop, List<Entity> targets, float radius, double range, float progress) {
      for (Entity target : targets) {
         if (entity.tickCount % 4 == 0) {
            target.invulnerableTime = 0;
         }

         entry.get(PowerProperty.DAMAGE_PROFILE).apply(target, entity, ModDamageSources.ENERGY, true);
      }

      if (mop instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK
         && !entity.level().isClientSide
         && FiskServerUtils.canEntityEdit(entity, hit.getBlockPos(), hit.getDirection(), ItemStack.EMPTY)
         && entry.get(PowerProperty.CAN_DO_GRIEFING)) {
         Griefing.melt(entity.level(), hit, GriefRules.ENERGYPROJ, 7, 3);
      }
   }
}
