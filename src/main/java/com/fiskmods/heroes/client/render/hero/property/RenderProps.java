package com.fiskmods.heroes.client.render.hero.property;

import java.util.function.Supplier;

/**
 * STUB(port): só as propriedades já portadas. As outras 8 (cúpula de sombra, telecinese,
 * tentáculos, teias...) continuam aceitas pelo bindProperty como StubResource, pelos nomes de JSHeroRenderer.PROPERTIES.
 */
public class RenderProps {
   static {
      register("camera_shake", RenderPropCameraShake.class, RenderPropCameraShake::new);
      register("charged_beam", RenderPropChargedBeam.class, RenderPropChargedBeam::new);
      register("cold_gun", RenderPropColdGun.class, RenderPropColdGun::new);
      register("energy_blast", RenderPropEnergyBlast.class, RenderPropEnergyBlast::new);
      register("energy_bolt", RenderPropEnergyBolt.class, RenderPropEnergyBolt::new);
      register("energy_manipulation", RenderPropEnergyManip.class, RenderPropEnergyManip::new);
      register("energy_projection", RenderPropEnergyProj.class, RenderPropEnergyProj::new);
      register("forcefield", RenderPropForcefield.class, RenderPropForcefield::new);
      register("gravity_manipulation", RenderPropGravityManip.class, RenderPropGravityManip::new);
      register("heat_vision", RenderPropHeatVision.class, RenderPropHeatVision::new);
      register("lightning_cast", RenderPropLightningCast.class, RenderPropLightningCast::new);
      register("livery", RenderPropLivery.class, RenderPropLivery::new);
      register("night_vision", RenderPropNightVision.class, RenderPropNightVision::new);
      register("opacity", RenderPropOpacity.class, RenderPropOpacity::new);
      register("particle_cloud", RenderPropCloud.class, RenderPropCloud::new);
      register("particles", RenderPropParticles.class, RenderPropParticles::new);
      register("repulsor_blast", RenderPropRepulsorBlast.class, RenderPropRepulsorBlast::new);
      register("spellcasting", RenderPropSpellcasting.class, RenderPropSpellcasting::new);
      register("trail", RenderPropTrail.class, RenderPropTrail::new);
   }

   /** Port: o registro roda uma vez, quando a classe carrega (no original era chamado no init do cliente). */
   public static void register() {
   }

   private static <T extends HeroRenderProp> void register(String key, Class<T> value, Supplier<T> factory) {
      HeroRenderProp.register("fiskheroes:" + key, value, factory);
   }
}
