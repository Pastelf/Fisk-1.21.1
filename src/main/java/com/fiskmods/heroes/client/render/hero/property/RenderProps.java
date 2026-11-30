package com.fiskmods.heroes.client.render.hero.property;

import java.util.function.Supplier;

/**
 * STUB(port): só as propriedades já portadas. As outras 25 (feixes, partículas, nuvens, opacidade, visão noturna,
 * tentáculos, teias...) continuam aceitas pelo bindProperty como StubResource, pelos nomes de JSHeroRenderer.PROPERTIES.
 */
public class RenderProps {
   static {
      register("camera_shake", RenderPropCameraShake.class, RenderPropCameraShake::new);
      register("trail", RenderPropTrail.class, RenderPropTrail::new);
   }

   /** Port: o registro roda uma vez, quando a classe carrega (no original era chamado no init do cliente). */
   public static void register() {
   }

   private static <T extends HeroRenderProp> void register(String key, Class<T> value, Supplier<T> factory) {
      HeroRenderProp.register("fiskheroes:" + key, value, factory);
   }
}
