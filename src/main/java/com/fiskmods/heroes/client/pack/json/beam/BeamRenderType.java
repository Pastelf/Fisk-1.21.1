package com.fiskmods.heroes.client.pack.json.beam;

import java.util.function.Supplier;

public enum BeamRenderType {
   LASER(BeamRendererLaser::new),
   LIGHTNING(BeamRendererLightning::new),
   LINE(BeamRendererLine::new);

   public final Supplier<IBeamRenderer> renderer;

   private BeamRenderType(Supplier<IBeamRenderer> renderer) {
      this.renderer = renderer;
   }
}
