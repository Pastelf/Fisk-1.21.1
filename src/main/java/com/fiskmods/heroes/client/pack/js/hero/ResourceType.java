package com.fiskmods.heroes.client.pack.js.hero;

import java.util.function.Function;

/**
 * STUB(port): só ANIMATION tem holder de verdade por enquanto. Os outros tipos (eventos de animação, modelos, rastros,
 * partículas, feixes, ícones, nuvens, formas, malhas e física de capa) ainda criam um {@link StubResource}; cada um
 * ganha o seu holder conforme for portado (Fase 5).
 */
public enum ResourceType {
   ANIMATION(AnimationHolder::new),
   ANIMATION_EVENT(null),
   MODEL(null),
   TRAIL(null),
   PARTICLE_EMITTER(null),
   BEAM_RENDERER(null),
   BEAM_CONSTELLATION(null),
   ICON(null),
   PARTICLE_CLOUD(null),
   SHAPE(null),
   MESH(null),
   CAPE_PHYSICS(null);

   /** null enquanto o tipo não foi portado. */
   public final Function<String, InitializableResource> factory;

   private ResourceType(Function<String, InitializableResource> func) {
      this.factory = func;
   }
}
