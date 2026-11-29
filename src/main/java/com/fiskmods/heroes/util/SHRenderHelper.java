package com.fiskmods.heroes.util;

import com.fiskmods.heroes.FiskHeroes;

/**
 * STUB(port): só a interpolação pelo partial tick, que os accessors de JS usam. O resto do SHRenderHelper (desenho)
 * entra com a renderização na Fase 5.
 */
public class SHRenderHelper {
   public static double interpolate(double curr, double prev) {
      return FiskMath.lerp(prev, curr, (double)FiskHeroes.proxy.getRenderTick());
   }

   public static float interpolate(float curr, float prev) {
      return FiskMath.lerp(prev, curr, FiskHeroes.proxy.getRenderTick());
   }
}
