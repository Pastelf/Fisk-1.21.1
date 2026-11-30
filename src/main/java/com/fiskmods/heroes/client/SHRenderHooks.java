package com.fiskmods.heroes.client;

import com.fiskmods.heroes.client.pack.json.trail.JsonTrail;
import com.fiskmods.heroes.client.pack.json.trail.JsonTrailFlicker;
import com.fiskmods.heroes.client.render.Lightning;
import com.fiskmods.heroes.client.render.LightningData;
import com.fiskmods.heroes.client.render.SHRenderTypes;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.speedster.TrailHandler;
import com.fiskmods.heroes.util.SHHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/**
 * STUB(port): só os raios (rastro e "flicker"). Port: tudo recebe o PoseStack e o MultiBufferSource no lugar da matriz
 * global e do Tessellator. O resto (fogo, itens em 1ª/3ª pessoa, blocos, GUI, estática de energia, clarão de tiro)
 * entra com os sistemas que o usam.
 */
public class SHRenderHooks {
   /**
    * As chamas cruzadas de um booster (como o fogo de um bloco em chamas), com as duas camadas do ícone.
    * Port: o Tessellator virou o VertexConsumer, e a rotação e a escala do fim (aplicadas no draw) vêm antes dos vértices.
    */
   public static void renderFire(PoseStack pose, VertexConsumer buffer, int light, int overlay, int color, TextureAtlasSprite layer0, TextureAtlasSprite layer1, float scale, float scaleY) {
      float x = -0.5F;
      float y = 0.0F;
      float z = -0.5F;
      pose.pushPose();
      pose.mulPose(Axis.XP.rotationDegrees(180.0F));
      pose.scale(scale, scale, scale);
      PoseStack.Pose last = pose.last();
      float u0 = layer0.getU0();
      float v0 = layer0.getV0();
      float u1 = layer0.getU1();
      float v1 = layer0.getV1();
      float d4 = x + 0.5F + 0.2F;
      float d5 = x + 0.5F - 0.2F;
      float d6 = z + 0.5F + 0.2F;
      float d7 = z + 0.5F - 0.2F;
      float d8 = x + 0.5F - 0.3F;
      float d9 = x + 0.5F + 0.3F;
      float d10 = z + 0.5F - 0.3F;
      float d11 = z + 0.5F + 0.3F;
      fireVertex(last, buffer, light, overlay, color, d8, y + scaleY, z + 1.0F, u1, v0);
      fireVertex(last, buffer, light, overlay, color, d4, y, z + 1.0F, u1, v1);
      fireVertex(last, buffer, light, overlay, color, d4, y, z, u0, v1);
      fireVertex(last, buffer, light, overlay, color, d8, y + scaleY, z, u0, v0);
      fireVertex(last, buffer, light, overlay, color, d9, y + scaleY, z, u1, v0);
      fireVertex(last, buffer, light, overlay, color, d5, y, z, u1, v1);
      fireVertex(last, buffer, light, overlay, color, d5, y, z + 1.0F, u0, v1);
      fireVertex(last, buffer, light, overlay, color, d9, y + scaleY, z + 1.0F, u0, v0);
      u0 = layer1.getU0();
      v0 = layer1.getV0();
      u1 = layer1.getU1();
      v1 = layer1.getV1();
      fireVertex(last, buffer, light, overlay, color, x + 1.0F, y + scaleY, d11, u1, v0);
      fireVertex(last, buffer, light, overlay, color, x + 1.0F, y, d7, u1, v1);
      fireVertex(last, buffer, light, overlay, color, x, y, d7, u0, v1);
      fireVertex(last, buffer, light, overlay, color, x, y + scaleY, d11, u0, v0);
      fireVertex(last, buffer, light, overlay, color, x, y + scaleY, d10, u1, v0);
      fireVertex(last, buffer, light, overlay, color, x, y, d6, u1, v1);
      fireVertex(last, buffer, light, overlay, color, x + 1.0F, y, d6, u0, v1);
      fireVertex(last, buffer, light, overlay, color, x + 1.0F, y + scaleY, d10, u0, v0);
      d4 = x + 0.5F - 0.5F;
      d5 = x + 0.5F + 0.5F;
      d6 = z + 0.5F - 0.5F;
      d7 = z + 0.5F + 0.5F;
      d8 = x + 0.5F - 0.4F;
      d9 = x + 0.5F + 0.4F;
      d10 = z + 0.5F - 0.4F;
      d11 = z + 0.5F + 0.4F;
      fireVertex(last, buffer, light, overlay, color, d8, y + scaleY, z, u0, v0);
      fireVertex(last, buffer, light, overlay, color, d4, y, z, u0, v1);
      fireVertex(last, buffer, light, overlay, color, d4, y, z + 1.0F, u1, v1);
      fireVertex(last, buffer, light, overlay, color, d8, y + scaleY, z + 1.0F, u1, v0);
      fireVertex(last, buffer, light, overlay, color, d9, y + scaleY, z + 1.0F, u0, v0);
      fireVertex(last, buffer, light, overlay, color, d5, y, z + 1.0F, u0, v1);
      fireVertex(last, buffer, light, overlay, color, d5, y, z, u1, v1);
      fireVertex(last, buffer, light, overlay, color, d9, y + scaleY, z, u1, v0);
      u0 = layer0.getU0();
      v0 = layer0.getV0();
      u1 = layer0.getU1();
      v1 = layer0.getV1();
      fireVertex(last, buffer, light, overlay, color, x, y + scaleY, d11, u0, v0);
      fireVertex(last, buffer, light, overlay, color, x, y, d7, u0, v1);
      fireVertex(last, buffer, light, overlay, color, x + 1.0F, y, d7, u1, v1);
      fireVertex(last, buffer, light, overlay, color, x + 1.0F, y + scaleY, d11, u1, v0);
      fireVertex(last, buffer, light, overlay, color, x + 1.0F, y + scaleY, d10, u0, v0);
      fireVertex(last, buffer, light, overlay, color, x + 1.0F, y, d6, u0, v1);
      fireVertex(last, buffer, light, overlay, color, x, y, d6, u1, v1);
      fireVertex(last, buffer, light, overlay, color, x, y + scaleY, d10, u1, v0);
      pose.popPose();
   }

   private static void fireVertex(PoseStack.Pose pose, VertexConsumer buffer, int light, int overlay, int color, float x, float y, float z, float u, float v) {
      buffer.addVertex(pose, x, y, z).setColor(color).setUv(u, v).setOverlay(overlay).setLight(light).setNormal(pose, 0.0F, 1.0F, 0.0F);
   }

   public static void renderLightning(PoseStack poseStack, MultiBufferSource buffers, Lightning lightning, float opacity) {
      if (lightning.rotateAngleZ != 0.0F) {
         poseStack.mulPose(Axis.ZP.rotationDegrees(lightning.rotateAngleZ));
      }

      if (lightning.rotateAngleY != 0.0F) {
         poseStack.mulPose(Axis.YP.rotationDegrees(lightning.rotateAngleY));
      }

      if (lightning.rotateAngleX != 0.0F) {
         poseStack.mulPose(Axis.XP.rotationDegrees(lightning.rotateAngleX));
      }

      drawLightningLine(poseStack, buffers, Vec3.ZERO, new Vec3(0.0, lightning.length, 0.0), 5.0F, 1.0F, lightning.lightningColor, lightning.scale, opacity, opacity);
      poseStack.translate(0.0F, lightning.length, 0.0F);

      for (Lightning child : lightning.children) {
         poseStack.pushPose();
         renderLightning(poseStack, buffers, child, opacity);
         poseStack.popPose();
      }
   }

   public static void doLightningAura(LivingEntity entity, Vec3 color, int density, float spread, float length) {
      float scale = Vars.SCALE.interpolate(entity);

      for (int i = 0; i < density; i++) {
         double d0 = (double)(entity.getRandom().nextFloat() * 2.0F - 1.0F);
         double d1 = (double)(entity.getRandom().nextFloat() * 2.0F - 1.0F);
         double d2 = (double)(entity.getRandom().nextFloat() * 2.0F - 1.0F);
         if (d0 * d0 + d1 * d1 + d2 * d2 >= 1.0) {
            double d3 = d0 * (double)entity.getBbWidth() / 4.0 * (double)spread;
            double d4 = (d1 * (double)spread * (double)scale + (double)entity.getBbHeight()) / 2.0;
            double d5 = d2 * (double)entity.getBbWidth() / 4.0 * (double)spread;
            Lightning lightning = SHHelper.createLightning(color, 0L, length * scale, scale);
            TrailHandler.getLightningData(entity).add(new LightningData(lightning, d3, d4, d5));
         }
      }
   }

   public static void doLightningAura(LivingEntity entity, JsonTrail trail) {
      if (trail.flicker != null) {
         JsonTrailFlicker f = trail.flicker.get();
         doLightningAura(entity, trail.flicker.getVecColor(entity), f.getDensity(), f.getSpread(), f.getLength());
      }
   }

   public static void drawLightningLine(
      PoseStack poseStack, MultiBufferSource buffers, Vec3 start, Vec3 end, float lineWidth, float innerLineWidth, Vec3 color, float scale, float alphaStart, float alphaEnd
   ) {
      if (start != null && end != null) {
         // STUB(port): o modo antigo (SHClientConfig.oldLightning, linhas de GL com glLineWidth) não existe no core profile.
         float r = (float)color.x;
         float g = (float)color.y;
         float b = (float)color.z;
         float length = (float)start.distanceTo(end);
         // Port: o ambientOcclusion do 1.7.10 ia de 0 a 2 (padrão 2); na 1.21 é ligado/desligado.
         int ao = Minecraft.getInstance().options.ambientOcclusion().get() ? 2 : 0;
         int layers = 6 + ao * 3;
         poseStack.pushPose();
         poseStack.translate(start.x, start.y, start.z);
         faceVec(poseStack, start, end);
         Matrix4f pose = poseStack.last().pose();

         for (int layer = 0; layer <= layers; layer++) {
            double size = ((double)innerLineWidth * 0.6 + (layer < layers ? (double)(lineWidth * (float)layer * (float)layer) * (0.125 / (double)layers) : 0.0)) * (double)scale;
            float w = (float)(size / 48.0);
            float opacityStart;
            float opacityEnd;
            VertexConsumer consumer;
            if (layer < layers) {
               consumer = buffers.getBuffer(SHRenderTypes.LIGHTNING_GLOW);
               opacityStart = alphaStart * 0.5F / (float)layers;
               opacityEnd = alphaEnd * 0.5F / (float)layers;
            } else {
               consumer = buffers.getBuffer(SHRenderTypes.LIGHTNING_CORE);
               opacityStart = Math.max(alphaStart - 0.2F, 0.0F);
               opacityEnd = Math.max(alphaEnd - 0.2F, 0.0F);
               r = g = b = 1.0F;
            }

            float s = opacityStart;
            float e = opacityEnd;
            // as 6 faces da caixa, na mesma ordem de vértices do original
            vertex(consumer, pose, w, w, length, r, g, b, e);
            vertex(consumer, pose, w, w, 0, r, g, b, s);
            vertex(consumer, pose, -w, w, 0, r, g, b, s);
            vertex(consumer, pose, -w, w, length, r, g, b, e);
            vertex(consumer, pose, -w, -w, 0, r, g, b, s);
            vertex(consumer, pose, w, -w, 0, r, g, b, s);
            vertex(consumer, pose, w, -w, length, r, g, b, e);
            vertex(consumer, pose, -w, -w, length, r, g, b, e);
            vertex(consumer, pose, -w, w, 0, r, g, b, s);
            vertex(consumer, pose, -w, -w, 0, r, g, b, s);
            vertex(consumer, pose, -w, -w, length, r, g, b, e);
            vertex(consumer, pose, -w, w, length, r, g, b, e);
            vertex(consumer, pose, w, -w, length, r, g, b, e);
            vertex(consumer, pose, w, -w, 0, r, g, b, s);
            vertex(consumer, pose, w, w, 0, r, g, b, s);
            vertex(consumer, pose, w, w, length, r, g, b, e);
            vertex(consumer, pose, w, -w, length, r, g, b, e);
            vertex(consumer, pose, w, w, length, r, g, b, e);
            vertex(consumer, pose, -w, w, length, r, g, b, e);
            vertex(consumer, pose, -w, -w, length, r, g, b, e);
            vertex(consumer, pose, -w, w, 0, r, g, b, s);
            vertex(consumer, pose, w, w, 0, r, g, b, s);
            vertex(consumer, pose, w, -w, 0, r, g, b, s);
            vertex(consumer, pose, -w, -w, 0, r, g, b, s);
         }

         poseStack.popPose();
      }
   }

   private static void vertex(VertexConsumer consumer, Matrix4f pose, float x, float y, float z, float r, float g, float b, float a) {
      consumer.addVertex(pose, x, y, z).setColor(r, g, b, a);
   }

   /** Era SHRenderHelper.faceVec: gira o PoseStack para o eixo Z apontar de src para dst. */
   public static void faceVec(PoseStack poseStack, Vec3 src, Vec3 dst) {
      double x = dst.x - src.x;
      double y = dst.y - src.y;
      double z = dst.z - src.z;
      double diff = Math.sqrt(x * x + z * z);
      float yaw = (float)(Math.atan2(z, x) * 180.0 / Math.PI) - 90.0F;
      float pitch = (float)(-(Math.atan2(y, diff) * 180.0 / Math.PI));
      poseStack.mulPose(Axis.YP.rotationDegrees(-yaw));
      poseStack.mulPose(Axis.XP.rotationDegrees(pitch));
   }
}
