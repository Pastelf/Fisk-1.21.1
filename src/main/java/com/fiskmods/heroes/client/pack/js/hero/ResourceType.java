package com.fiskmods.heroes.client.pack.js.hero;

import java.util.function.Function;

/**
 * STUB(port): só ANIMATION, TRAIL, ICON, MODEL, BEAM_RENDERER e SHAPE têm holder de verdade por enquanto. Os outros tipos (eventos de animação,
 * partículas, constelações de feixes, nuvens, malhas e física de capa) ainda criam um {@link StubResource}; cada um
 * ganha o seu holder conforme for portado (Fase 5).
 */
public enum ResourceType {
   ANIMATION(AnimationHolder::new),
   ANIMATION_EVENT(null),
   MODEL(ModelHolder::new),
   TRAIL(TrailHolder::new),
   PARTICLE_EMITTER(null),
   BEAM_RENDERER(BeamRendererHolder::new),
   BEAM_CONSTELLATION(null),
   ICON(IconHolder::new),
   PARTICLE_CLOUD(null),
   SHAPE(ShapeHolder::new),
   MESH(null),
   CAPE_PHYSICS(null);

   /** null enquanto o tipo não foi portado. */
   public final Function<String, InitializableResource> factory;

   private ResourceType(Function<String, InitializableResource> func) {
      this.factory = func;
   }
}
