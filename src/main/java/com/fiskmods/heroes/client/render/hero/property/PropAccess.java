package com.fiskmods.heroes.client.render.hero.property;

import com.fiskmods.heroes.client.pack.json.trail.JsonTrail;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.util.Phase;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/** STUB(port): só os acessos das propriedades já portadas. */
public class PropAccess {
   public static boolean isActive(HeroRenderProp prop, Entity entity) {
      return prop.isActive(entity);
   }

   public static void onClientTick(HeroRenderProp prop, LivingEntity entity, HeroIteration iter, int slot, Phase phase) {
      prop.onClientTick(entity, iter, slot, phase);
   }

   public static BeamRenderData toData(AbstractRenderPropBeam prop, BeamRenderData defData) {
      return prop.toData(defData);
   }

   public static float getOpacity(RenderPropOpacity prop, Entity entity, String renderLayer) {
      return prop.getOpacity(entity, renderLayer);
   }

   public static JsonTrail getTrail(RenderPropTrail prop) {
      return prop.getTrail();
   }
}
