package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.util.Raytrace;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.HitResult;

/**
 * Modifiers de raio contínuo (visão de calor, projeção de energia, raio carregado): a cada tick o raio sai dos olhos,
 * acha o que acerta e guarda o comprimento (HEAT_VISION_LENGTH, que o desenho do feixe usa).
 * No cliente, o ponto de impacto solta as partículas do emissor da propriedade do feixe (o EffectBeam.doParticles).
 * Port: o getRenderProp (a classe da propriedade de render, só do cliente) virou o getBeamEffect, o nome do EffectBeam,
 * e o doParticles passa pelo proxy.
 */
public interface IBeamModifier {
   void onShoot(LivingEntity entity, Hero hero, ModifierEntry entry, HitResult mop, List<Entity> targets, float radius, double range, float progress);

   /** O nome do EffectBeam deste raio (HEAT_VISION, ENERGY_PROJ, CHARGED_BEAM). */
   String getBeamEffect();

   default void shoot(LivingEntity entity, Hero hero, ModifierEntry entry, float progress) {
      float scale = Vars.SCALE.get(entity);
      float radius = entry.get(PowerProperty.RADIUS) * scale;
      float range = entry.get(PowerProperty.RANGE) * scale * progress;
      List<Entity> targets = new ArrayList<>();
      HitResult mop = Raytrace.rayTrace(entity, targets, radius, (double)range);
      this.onShoot(entity, hero, entry, mop, targets, radius, (double)range, progress);
      Vars.HEAT_VISION_LENGTH.set(entity, Raytrace.distance(entity, mop, range, 1.0F));
      if (entity.level().isClientSide) {
         FiskHeroes.proxy.spawnBeamParticles(entity, this.getBeamEffect(), mop, scale);
      }
   }
}
