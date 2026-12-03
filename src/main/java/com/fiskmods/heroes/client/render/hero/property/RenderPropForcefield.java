package com.fiskmods.heroes.client.render.hero.property;

import com.fiskmods.heroes.client.model.ModelSphere;
import com.fiskmods.heroes.client.render.SHRenderTypes;
import com.fiskmods.heroes.client.render.effect.EffectForcefield;
import com.fiskmods.heroes.client.render.effect.EffectRenderHandler;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.mapper.Accessor;
import com.fiskmods.heroes.util.Phase;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.FastColor;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Vector3f;

/**
 * O campo de força em volta do herói (o escudo do Anti-Monitor): uma esfera com o brilho de encantamento correndo, na
 * cor da propriedade, somada ao que está atrás.
 * STUB(port): o "data" (FloatData) do Effect, o formato antigo de renderer em JSON, que nenhum herói do mod usa.
 */
public class RenderPropForcefield extends AbstractRenderPropColor {
   final Vector3f offset = new Vector3f();
   final Vector3f rotation = new Vector3f();
   final Vector3f renderScale = new Vector3f();
   int[] shape = new int[]{36, 18};
   public float opacity = 1.0F;

   public HeroRenderProp setOffset(float x, float y, float z) {
      this.offset.set(x, y, z);
      return this;
   }

   public HeroRenderProp setRotation(float x, float y, float z) {
      this.rotation.set(x, y, z);
      return this;
   }

   public HeroRenderProp setScale(float x, float y, float z) {
      this.renderScale.set(x, y, z);
      return this;
   }

   public HeroRenderProp setScale(float scale) {
      return this.setScale(scale, scale, scale);
   }

   @Accessor.ParamNames({"x", "y"})
   @Accessor.ParamDescs({"The amount of polygon faces going around the horizontal axis", "The amount of polygon faces going around the vertical axis"})
   @Accessor.Desc("Sets the shape of the forcefield to be rendered.")
   public HeroRenderProp setShape(int x, int y) {
      this.shape[0] = x;
      this.shape[1] = y;
      return this;
   }

   @Override
   void onClientTick(LivingEntity entity, HeroIteration iter, int slot, Phase phase) {
      if (phase == Phase.END && entity.level().isClientSide && (slot < 0 || slot == iter.hero.getCorePieceOfSet()) && this.shouldRender(entity)) {
         EffectRenderHandler.addPersistent(entity, EffectForcefield.INSTANCE);
      }
   }

   @Accessor.Hide
   public boolean shouldRender(Entity entity) {
      return this.isActive(entity) && this.opacity > 0.0F;
   }

   /** O desenho, só do cliente (as assinaturas com classes do cliente não podem estar na propriedade, que o servidor também lê). */
   public static final class Renderer {
      private static final Map<Integer, ModelSphere> MODELS = new HashMap<>();

      private Renderer() {
      }

      public static void renderForcefield(RenderPropForcefield prop, PoseStack pose, MultiBufferSource buffers, Entity entity, float scale, float partialTicks) {
         if (prop.opacity > 0.0F) {
            pose.pushPose();
            pose.translate(prop.offset.x * scale, prop.offset.y * scale, prop.offset.z * scale);
            // era o SHRenderHelper.applyRotation e o applyScale (que não escalava com o vetor zerado)
            if (prop.rotation.x != 0.0F) {
               pose.mulPose(Axis.XP.rotationDegrees(prop.rotation.x));
            }

            if (prop.rotation.y != 0.0F) {
               pose.mulPose(Axis.YP.rotationDegrees(prop.rotation.y));
            }

            if (prop.rotation.z != 0.0F) {
               pose.mulPose(Axis.ZP.rotationDegrees(prop.rotation.z));
            }

            if (prop.renderScale.x != 0.0F || prop.renderScale.y != 0.0F || prop.renderScale.z != 0.0F) {
               pose.scale(prop.renderScale.x, prop.renderScale.y, prop.renderScale.z);
            }

            pose.mulPose(Axis.XP.rotationDegrees(180.0F));
            render(prop, pose, buffers, entity, partialTicks);
            pose.popPose();
         }
      }

      /**
       * As duas camadas do brilho de encantamento, cada uma correndo num sentido.
       * Port: a matriz de textura que o original montava à mão está no RenderType (SHRenderTypes.forcefield), que lê o
       * tempo na hora de desenhar; por isso cada camada é desenhada (endBatch) logo em seguida. O shader do brilho da 1.21
       * descarta pixels com alfa abaixo de 0,1, então a opacidade vai na cor (com a mistura SRC_ALPHA/ONE dá no mesmo).
       */
      private static void render(RenderPropForcefield prop, PoseStack pose, MultiBufferSource buffers, Entity entity, float partialTicks) {
         float[] rgb = prop.color.getRGB();
         float o = Math.min(prop.opacity, 1.0F);
         int color = FastColor.ARGB32.colorFromFloat(1.0F, rgb[0] * o, rgb[1] * o, rgb[2] * o);
         ModelSphere model = getModel(prop.shape[0], prop.shape[1]);
         SHRenderTypes.forcefieldTicks = (float)entity.tickCount + partialTicks;

         for (int i = 0; i < 2; i++) {
            RenderType type = SHRenderTypes.forcefield(i);
            model.render(pose, buffers.getBuffer(type), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, color);
            if (buffers instanceof MultiBufferSource.BufferSource source) {
               source.endBatch(type);
            }
         }
      }

      static ModelSphere getModel(int equatorSegs, int domeSegs) {
         return MODELS.computeIfAbsent(Objects.hash(equatorSegs, domeSegs), k -> new ModelSphere(1.0F, equatorSegs, domeSegs));
      }
   }
}
