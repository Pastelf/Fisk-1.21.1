package com.fiskmods.heroes.client.render;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.fiskmods.heroes.FiskHeroes;
import com.mojang.blaze3d.platform.NativeImage;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import com.mojang.blaze3d.systems.RenderSystem;
import org.joml.Matrix4f;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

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

   private record EffectKey(ResourceLocation texture, boolean glow, boolean additive, boolean depthEqual, boolean depthMask, boolean cull) {
   }

   private static final Map<EffectKey, RenderType> HERO_EFFECTS = new HashMap<>();
   private static final ResourceLocation WHITE = FiskHeroes.id("dynamic/white");
   private static boolean whiteRegistered;

   /**
    * O traje e os efeitos dos renderers com o estado de GL do original (SHRenderHelper.setupRenderHero e o que cada
    * efeito mudava). A passada normal usa o shader de entidade translúcida (com luz e sombreado); a de brilho usa o dos
    * olhos (sem lightmap nem sombreado, como o GL_LIGHTING desligado com luz cheia), mas com a mistura normal.
    */
   public static RenderType heroEffect(ResourceLocation texture, boolean glow, boolean additive, boolean depthEqual, boolean depthMask, boolean cull) {
      return HERO_EFFECTS.computeIfAbsent(new EffectKey(texture, glow, additive, depthEqual, depthMask, cull), key -> {
         RenderType.CompositeState.CompositeStateBuilder builder = RenderType.CompositeState.builder()
            .setShaderState(key.glow ? RENDERTYPE_EYES_SHADER : RENDERTYPE_ENTITY_TRANSLUCENT_SHADER)
            .setTextureState(new RenderStateShard.TextureStateShard(key.texture, false, false))
            .setTransparencyState(key.additive ? LIGHTNING_TRANSPARENCY : TRANSLUCENT_TRANSPARENCY)
            .setCullState(key.cull ? CULL : NO_CULL)
            .setDepthTestState(key.depthEqual ? EQUAL_DEPTH_TEST : LEQUAL_DEPTH_TEST)
            .setWriteMaskState(key.depthMask ? COLOR_DEPTH_WRITE : COLOR_WRITE)
            .setOverlayState(OVERLAY);
         if (!key.glow) {
            builder.setLightmapState(LIGHTMAP);
         }

         return create("fiskheroes_hero_effect", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1536, true, true, builder.createCompositeState(true));
      });
   }

   /** O tempo (ticks da entidade) que a matriz de textura do campo de força lê ao desenhar. Só na thread de render. */
   public static float forcefieldTicks;
   private static final RenderType[] FORCEFIELD = new RenderType[2];

   /**
    * Uma camada do campo de força: o brilho de encantamento (no 1.7.10, o enchanted_item_glint) com a matriz de textura
    * do original (escala 1/3, giro de 30° ou -30° e o deslocamento que corre com o tempo), somado (SRC_ALPHA/ONE), sem
    * escrever profundidade e com luz cheia. Port: o shader do redemoinho de energia (o do creeper carregado) é o da 1.21
    * que usa a cor do vértice e a matriz de textura.
    */
   public static RenderType forcefield(int layer) {
      if (FORCEFIELD[layer] == null) {
         FORCEFIELD[layer] = create(
            "fiskheroes_forcefield_" + layer,
            DefaultVertexFormat.NEW_ENTITY,
            VertexFormat.Mode.QUADS,
            1536,
            false,
            true,
            RenderType.CompositeState.builder()
               .setShaderState(RENDERTYPE_ENERGY_SWIRL_SHADER)
               .setTextureState(new RenderStateShard.TextureStateShard(ItemRenderer.ENCHANTED_GLINT_ITEM, true, false))
               .setTexturingState(new RenderStateShard.TexturingStateShard("fiskheroes_forcefield_texturing_" + layer, () -> {
                  float f1 = forcefieldTicks * (0.001F + (float)layer * 0.003F) * 20.0F;
                  float f2 = 0.33333334F;
                  RenderSystem.setTextureMatrix(new Matrix4f().scale(f2).rotateZ((float)Math.toRadians(30 - layer * 60)).translate(0.0F, f1, 0.0F));
               }, RenderSystem::resetTextureMatrix))
               .setTransparencyState(LIGHTNING_TRANSPARENCY)
               .setCullState(CULL)
               .setWriteMaskState(COLOR_WRITE)
               .createCompositeState(false)
         );
      }

      return FORCEFIELD[layer];
   }

   private record LineKey(float width, boolean additive, boolean depthMask) {
   }

   private static final Map<LineKey, RenderType> BEAM_LINES = new HashMap<>();

   /**
    * Port: a linha dos feixes "LINE" (BeamRendererLine), no lugar do GL_LINE_STRIP com glLineWidth: o shader de linhas
    * da 1.21, com a largura em pixels (arredondada a 1/4 de pixel, para não criar um RenderType por quadro), luz cheia,
    * sem textura e com a mistura aditiva quando o feixe brilha.
    */
   public static RenderType beamLine(float width, boolean additive, boolean depthMask) {
      float w = Math.max(Math.round(width * 4.0F) / 4.0F, 0.25F);
      return BEAM_LINES.computeIfAbsent(new LineKey(w, additive, depthMask), key -> create(
         "fiskheroes_beam_line",
         DefaultVertexFormat.POSITION_COLOR_NORMAL,
         VertexFormat.Mode.LINES,
         1536,
         false,
         true,
         RenderType.CompositeState.builder()
            .setShaderState(RENDERTYPE_LINES_SHADER)
            .setLineState(new RenderStateShard.LineStateShard(java.util.OptionalDouble.of(key.width)))
            .setTransparencyState(key.additive ? LIGHTNING_TRANSPARENCY : TRANSLUCENT_TRANSPARENCY)
            .setCullState(NO_CULL)
            .setWriteMaskState(key.depthMask ? COLOR_DEPTH_WRITE : COLOR_WRITE)
            .createCompositeState(false)
      ));
   }

   /** Port: uma textura branca 1x1, para os efeitos que desligavam a textura (GL_TEXTURE_2D) e desenhavam só a cor. */
   public static ResourceLocation whiteTexture() {
      // Sem o jogo aberto (testes) não há onde registrar; só o nome é usado.
      if (!whiteRegistered && Minecraft.getInstance() != null) {
         whiteRegistered = true;
         NativeImage image = new NativeImage(1, 1, false);
         image.setPixelRGBA(0, 0, 0xFFFFFFFF);
         Minecraft.getInstance().getTextureManager().register(WHITE, new DynamicTexture(image));
      }

      return WHITE;
   }

   private SHRenderTypes(String name, VertexFormat format, VertexFormat.Mode mode, int bufferSize, boolean affectsCrumbling, boolean sortOnUpload, Runnable setup, Runnable clear) {
      super(name, format, mode, bufferSize, affectsCrumbling, sortOnUpload, setup, clear);
   }
}
