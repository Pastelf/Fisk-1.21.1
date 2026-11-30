package com.fiskmods.heroes.client.pack.json.beam;

import com.fiskmods.heroes.client.render.SHRenderTypes;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.io.IOException;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/**
 * O feixe "linha": uma linha de GL com a largura em pixels, com ou sem brilho em camadas (bloom).
 * Port: o glLineWidth virou o shader de linhas da 1.21 (SHRenderTypes.beamLine, que também desenha a largura em pixels
 * da tela). O original trocava a largura entre os dois vértices, mas o GL só usava a do momento do draw (a do fim,
 * scale1); aqui vale essa. O GL_LINE_STRIP de dois vértices é uma linha só (Mode.LINES).
 */
public class BeamRendererLine implements IBeamRenderer {
   private boolean isGlowing = true;
   private Bloom bloom;

   @Override
   public void render(
      PoseStack pose,
      MultiBufferSource buffers,
      Entity anchor,
      float width,
      float height,
      float beamScale,
      Long seed,
      Vec3 src,
      Vec3 dst,
      Vec3 color,
      float opacity0,
      float opacity1,
      float scale0,
      float scale1,
      float time,
      float scale,
      boolean isClientPlayer,
      boolean isFirstPerson,
      float partialTicks
   ) {
      if (this.bloom == null) {
         double w = (double)((width + height) * scale * 400.0F);
         this.drawLine(pose, buffers, (isFirstPerson ? w * 2.0 : w) * (double)scale1, true, src, dst, color, opacity0, opacity1);
      } else {
         int layers = Math.max(Mth.floor((double)(6 + IBeamRenderer.ambientOcclusion() * 10) * this.bloom.getQuality()), 2);
         float alpha = 1.0F / (float)layers * this.bloom.getStrength();
         boolean depthMask = true;
         if (alpha * opacity0 < 1.0F && alpha * opacity1 < 1.0F || this.isGlowing) {
            depthMask = false;
         }

         for (int layer = 1; layer <= layers; layer++) {
            double size = 0.0;
            if (layer < layers) {
               size = Math.pow((double)layer / (double)layers, this.bloom.getDropoff()) * this.bloom.getSpread();
            } else {
               alpha = 1.0F;
               if (opacity1 >= 1.0F && opacity0 >= 1.0F && !this.isGlowing) {
                  depthMask = true;
               }
            }

            double w = ((double)(width + height) + size * 2.0) * (double)scale * 400.0;
            this.drawLine(pose, buffers, (isFirstPerson ? w * 2.0 : w) * (double)scale1, depthMask, src, dst, color, alpha * opacity0, alpha * opacity1);
         }
      }
   }

   private void drawLine(PoseStack pose, MultiBufferSource buffers, double lineWidth, boolean depthMask, Vec3 src, Vec3 dst, Vec3 color, float alpha0, float alpha1) {
      VertexConsumer consumer = buffers.getBuffer(SHRenderTypes.beamLine((float)lineWidth, this.isGlowing, depthMask));
      PoseStack.Pose last = pose.last();
      Vec3 normal = dst.subtract(src).normalize();
      float r = (float)color.x;
      float g = (float)color.y;
      float b = (float)color.z;
      consumer.addVertex(last, (float)src.x, (float)src.y, (float)src.z)
         .setColor(r, g, b, Mth.clamp(alpha0, 0.0F, 1.0F))
         .setNormal(last, (float)normal.x, (float)normal.y, (float)normal.z);
      consumer.addVertex(last, (float)dst.x, (float)dst.y, (float)dst.z)
         .setColor(r, g, b, Mth.clamp(alpha1, 0.0F, 1.0F))
         .setNormal(last, (float)normal.x, (float)normal.y, (float)normal.z);
   }

   /**
    * Port: o estado de GL (mistura aditiva quando brilha, luz cheia, sem textura, a largura da linha) vai no RenderType
    * de cada linha (SHRenderTypes.beamLine).
    */
   @Override
   public void preRender(PoseStack pose, boolean isAlreadyGlowing) {
   }

   @Override
   public void postRender(PoseStack pose, boolean isAlreadyGlowing) {
   }

   @Override
   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      if (name.equals("isGlowing") && next == JsonToken.BOOLEAN) {
         this.isGlowing = in.nextBoolean();
      } else if (name.equals("bloom")) {
         this.bloom = Bloom.read(in);
      } else {
         in.skipValue();
      }
   }
}
