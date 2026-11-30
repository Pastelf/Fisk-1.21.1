package com.fiskmods.heroes.common.hero.modifier;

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
 * Port: o getRenderProp (a classe da propriedade de render, só do cliente) saiu da interface: só o doParticles usava.
 * STUB(port): as partículas no ponto de impacto (doParticles, com o particleType da propriedade do feixe) entram com
 * as partículas dos heropacks (JsonParticles).
 */
public interface IBeamModifier {
   void onShoot(LivingEntity entity, Hero hero, ModifierEntry entry, HitResult mop, List<Entity> targets, float radius, double range, float progress);

   default void shoot(LivingEntity entity, Hero hero, ModifierEntry entry, float progress) {
      float scale = Vars.SCALE.get(entity);
      float radius = entry.get(PowerProperty.RADIUS) * scale;
      float range = entry.get(PowerProperty.RANGE) * scale * progress;
      List<Entity> targets = new ArrayList<>();
      HitResult mop = Raytrace.rayTrace(entity, targets, radius, (double)range);
      this.onShoot(entity, hero, entry, mop, targets, radius, (double)range, progress);
      Vars.HEAT_VISION_LENGTH.set(entity, Raytrace.distance(entity, mop, range, 1.0F));
   }
}
