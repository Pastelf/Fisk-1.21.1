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
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/**
 * STUB(port): só os raios (rastro e "flicker"). Port: tudo recebe o PoseStack e o MultiBufferSource no lugar da matriz
 * global e do Tessellator. O resto (fogo, itens em 1ª/3ª pessoa, blocos, GUI, estática de energia, clarão de tiro)
 * entra com os sistemas que o usam.
 */
public class SHRenderHooks {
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
