package com.fiskmods.heroes.client.render.hero.effect.js;

import java.util.function.Supplier;

/**
 * Os efeitos do createEffect.
 * STUB(port): só os que redesenham o corpo (overlay, glowerlay, metal_heat, vibration). Os outros 12 (cape, chest,
 * wings, ears, antennae, shield, opening_mask, arm_overlay, booster, model, lines, wingsuit) precisam de modelos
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
   }

   private static void register(String key, Supplier<? extends HeroEffectJS> value) {
      HeroEffectJS.register("fiskheroes:" + key, value);
   }
}
