package com.fiskmods.heroes.client.render;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderType;

/**
 * Port: os RenderTypes no lugar dos estados de GL que o original ligava à mão (SHRenderHelper.setupRenderLightning:
 * sem textura, sem luz, mistura aditiva SRC_ALPHA/ONE). Os raios têm o brilho (camadas de fora, sem escrever
 * profundidade) e o núcleo branco (escreve profundidade), como no original.
 */
public final class SHRenderTypes extends RenderType {
   public static final RenderType LIGHTNING_GLOW = create(
      "fiskheroes_lightning_glow",
      DefaultVertexFormat.POSITION_COLOR,
      VertexFormat.Mode.QUADS,
      1536,
      false,
      true,
      RenderType.CompositeState.builder()
         .setShaderState(RENDERTYPE_LIGHTNING_SHADER)
         .setWriteMaskState(COLOR_WRITE)
         .setTransparencyState(LIGHTNING_TRANSPARENCY)
         .createCompositeState(false)
   );
   public static final RenderType LIGHTNING_CORE = create(
      "fiskheroes_lightning_core",
      DefaultVertexFormat.POSITION_COLOR,
      VertexFormat.Mode.QUADS,
      1536,
      false,
      true,
      RenderType.CompositeState.builder()
         .setShaderState(RENDERTYPE_LIGHTNING_SHADER)
         .setWriteMaskState(COLOR_DEPTH_WRITE)
         .setTransparencyState(LIGHTNING_TRANSPARENCY)
         .createCompositeState(false)
   );

   private SHRenderTypes(String name, VertexFormat format, VertexFormat.Mode mode, int bufferSize, boolean affectsCrumbling, boolean sortOnUpload, Runnable setup, Runnable clear) {
      super(name, format, mode, bufferSize, affectsCrumbling, sortOnUpload, setup, clear);
   }
}
