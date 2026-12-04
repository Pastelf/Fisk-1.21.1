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
 * A visão de calor: enquanto ligada, o raio sai dos olhos a cada tick; o heat_vision_timer liga o desenho em 4 ticks.
 * Port: o EffectRenderHandler.addPersistent (só do cliente) passa pelo proxy.
 * Cada alvo no raio leva o perfil de dano (BURN) e o bloco atingido derrete (Griefing.melt).
 */
public class ModifierHeatVision extends Modifier implements IBeamModifier {
   public static final String KEY = "HEAT_VISION";

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END) {
         boolean flag = Vars.HEAT_VISION.get(entity);
         if (enabled) {
            if (entity.level().isClientSide && Vars.HEAT_VISION_TIMER.get(entity) > 0.0F) {
               FiskHeroes.proxy.addPersistentEffect(entity, "HEAT_VISION");
            }

            if (flag) {
               this.shoot(entity, hero, entry, 1.0F);
            }

            if (entity.level().isClientSide && FiskHeroes.proxy.isClientPlayer(entity) && !entry.get(PowerProperty.IS_TOGGLE)) {
               Vars.HEAT_VISION.set(entity, hero.isKeyPressed(entity, "HEAT_VISION")).sync();
            }
         }

         SHHelper.incr(Vars.HEAT_VISION_TIMER, entity, 4.0F, flag);
      }
   }

   @Override
   public String getBeamEffect() {
      return "HEAT_VISION";
   }

   @Override
   public void onShoot(LivingEntity entity, Hero hero, ModifierEntry entry, HitResult mop, List<Entity> targets, float radius, double range, float progress) {
      for (Entity target : targets) {
         entry.get(PowerProperty.DAMAGE_PROFILE).apply(target, entity, ModDamageSources.BURN, true);
      }

      if (mop instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK
         && !entity.level().isClientSide
         && FiskServerUtils.canEntityEdit(entity, hit.getBlockPos(), hit.getDirection(), ItemStack.EMPTY)
         && entry.get(PowerProperty.CAN_DO_GRIEFING)) {
         Griefing.melt(entity.level(), hit, GriefRules.HEATVISION, 15, 3);
      }
   }
}
