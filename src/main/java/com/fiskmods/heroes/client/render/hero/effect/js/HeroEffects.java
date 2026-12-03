package com.fiskmods.heroes.client.render.hero.effect.js;

import java.util.function.Supplier;

/**
 * Os efeitos do createEffect.
 * STUB(port): falta o wings (precisa do ModelFalconWings e da animação de asas, AnimationType.WING), que continua
 * StubResource (JSHeroRenderer.createEffect) até a próxima camada da Fase 5.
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
      register("chest", HeroEffectChest::new);
      register("ears", HeroEffectEars::new);
      register("antennae", HeroEffectAntennae::new);
      register("opening_mask", HeroEffectOpeningMask::new);
      register("arm_overlay", HeroEffectArmOverlay::new);
      register("wingsuit", HeroEffectWingsuit::new);
   }

   private static void register(String key, Supplier<? extends HeroEffectJS> value) {
      HeroEffectJS.register("fiskheroes:" + key, value);
   }
}
