package com.fiskmods.heroes.client.pack.js.hero;

import java.util.function.Function;

/**
 * STUB(port): só ANIMATION, TRAIL, ICON, MODEL, BEAM_RENDERER, BEAM_CONSTELLATION, SHAPE, MESH, CAPE_PHYSICS e PARTICLE_CLOUD têm holder de verdade
 * por enquanto. Os outros tipos (eventos de animação e emissores de partículas) ainda criam um {@link StubResource}; cada um
 * ganha o seu holder conforme for portado (Fase 5).
 */
public enum ResourceType {
   ANIMATION(AnimationHolder::new),
   ANIMATION_EVENT(null),
   MODEL(ModelHolder::new),
   TRAIL(TrailHolder::new),
   PARTICLE_EMITTER(null),
   BEAM_RENDERER(BeamRendererHolder::new),
   BEAM_CONSTELLATION(BeamConstlnHolder::new),
   ICON(IconHolder::new),
   PARTICLE_CLOUD(CloudHolder::new),
   SHAPE(ShapeHolder::new),
   MESH(MeshHolder::new),
   CAPE_PHYSICS(CapePhysicsHolder::new);

   /** null enquanto o tipo não foi portado. */
   public final Function<String, InitializableResource> factory;

   private ResourceType(Function<String, InitializableResource> func) {
      this.factory = func;
   }
}
