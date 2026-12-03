package com.fiskmods.heroes.client.render.hero.effect.js;

import java.util.function.Supplier;

/**
 * Os efeitos do createEffect.
 * STUB(port): feitos overlay, glowerlay, metal_heat, vibration, shield, booster, model, lines e cape. Os outros 7 (chest,
 * wings, ears, antennae, opening_mask, arm_overlay, wingsuit) precisam de modelos
 * próprios e continuam StubResource (JSHeroRenderer.createEffect) até as próximas camadas da Fase 5.
 */
public class HeroEffects {
   private static boolean registered;

   public static void register() {
      if (registered) {
         return;
      }

      registered = true;
      register("overlay", HeroEffectOverlay::new);
      register("metal_heat", HeroEffectMetalHeat::new);
      register("vibration", HeroEffectVibration::new);
      register("glowerlay", HeroEffectGlowerlay::new);
      register("shield", HeroEffectShield::new);
      register("booster", HeroEffectBooster::new);
      register("model", HeroEffectModel::new);
      register("lines", HeroEffectLines::new);
      register("cape", HeroEffectCape::new);
   }

   private static void register(String key, Supplier<? extends HeroEffectJS> value) {
      HeroEffectJS.register("fiskheroes:" + key, value);
   }
}
