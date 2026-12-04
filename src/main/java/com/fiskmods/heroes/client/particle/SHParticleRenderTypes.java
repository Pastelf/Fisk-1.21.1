package com.fiskmods.heroes.client.particle;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;

/**
 * Os tipos de render das partículas do mod.
 * Port: no 1.7.10 o coremod acrescentava ao EffectRenderer a camada 4 (a folha de partículas do mod,
 * {@code textures/particle/particles.png}) e as partículas com textura própria (camada 3) faziam o próprio GL. Na 1.21
 * cada textura vira um ParticleRenderType (a NeoForge aceita tipos próprios), com o estado de GL das camadas do 1.7.10:
 * mistura normal e sem escrever profundidade. O {@link #ADDITIVE} é o atlas de partículas com mistura aditiva (o
 * GL_ONE_MINUS_CONSTANT_ALPHA do original, com a constante 0, da energia da estrela anã).
 */
public final class SHParticleRenderTypes {
   private static final Map<ResourceLocation, ParticleRenderType> TRANSLUCENT = new HashMap<>();
   public static final ParticleRenderType ADDITIVE = new ParticleRenderType() {
      @Override
      public BufferBuilder begin(Tesselator tesselator, TextureManager textureManager) {
         RenderSystem.depthMask(false);
         RenderSystem.enableBlend();
         RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
         RenderSystem.setShader(GameRenderer::getParticleShader);
         RenderSystem.setShaderTexture(0, TextureAtlas.LOCATION_PARTICLES);
         return tesselator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.PARTICLE);
      }

      @Override
      public String toString() {
         return "fiskheroes:ADDITIVE";
      }
   };

   private SHParticleRenderTypes() {
   }

   /** Mistura normal com a textura dada, sem escrever profundidade. */
   public static ParticleRenderType translucent(ResourceLocation texture) {
      return TRANSLUCENT.computeIfAbsent(texture, t -> new ParticleRenderType() {
         @Override
         public BufferBuilder begin(Tesselator tesselator, TextureManager textureManager) {
            RenderSystem.depthMask(false);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.setShader(GameRenderer::getParticleShader);
            RenderSystem.setShaderTexture(0, t);
            return tesselator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.PARTICLE);
         }

         @Override
         public String toString() {
            return "fiskheroes:TRANSLUCENT[" + t + "]";
         }
      });
   }
}
