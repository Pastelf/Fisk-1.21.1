package com.fiskmods.heroes.client.pack.json.beam;

import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.function.Function;
import com.fiskmods.heroes.client.SHRenderHooks;
import com.fiskmods.heroes.client.render.SHRenderTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.util.Mth;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

/** O feixe "laser": uma caixa com a textura do feixe, brilho em camadas (bloom), núcleo, giro e pulsos. */
public class BeamRendererLaser implements IBeamRenderer {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("fiskheroes", "textures/entity/beam.png");
   private float spin;
   private Pulse pulse;
   private Bloom bloom;
   private CoreRender core;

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
      BeamTessellator tessellator = new BeamTessellator();
      boolean depthMask = true;
      boolean additive = true;
      float t = (float)Mth.floor(time * 0.1F) - time * 0.2F;
      float alpha = 1.0F;
      float bScale = 1.0F;
      int layers = 6 + IBeamRenderer.ambientOcclusion() * 10;
      pose.pushPose();
      pose.translate(src.x, src.y, src.z);
      SHRenderHooks.faceVec(pose, src, dst);
      if (this.spin != 0.0F) {
         pose.mulPose(Axis.ZP.rotationDegrees(time * this.spin));
      }

      if (this.bloom != null) {
         layers = Math.max(Mth.floor((double)layers * this.bloom.getQuality()), 2);
         alpha = 1.0F / (float)layers * this.bloom.getStrength();
         if (this.bloom.scaleToSize()) {
            bScale = Math.min(width, height);
         }
      } else {
         layers = 1;
      }

      double dist = src.distanceTo(dst);

      for (int layer = 1; layer <= layers; layer++) {
         double size = 0.0;
         Vec3 c = color;
         if (layer >= layers) {
            depthMask = true;
            if (this.core == null) {
               break;
            }

            c = SHRenderHelper.getColorFromHex(this.core.getColor());
            alpha = 1.0F;
         } else {
            depthMask = false;
            size = Math.pow((double)layer / (double)layers, this.bloom.getDropoff()) * this.bloom.getSpread();
         }

         double length = dist;
         double w = ((double)width + size * (double)bScale) * (double)scale / 2.0;
         double h = ((double)height + size * (double)bScale) * (double)scale / 2.0;
         float minV = t * 2.0F;
         float maxV = (float)(dist / Math.min(w, h) / 2.0) + minV;
         tessellator.startDrawingQuads();
         if (layer < layers && this.pulse != null) {
            float segments = (float)Mth.ceil(dist / Math.max(this.pulse.getLength(), 0.5) * 2.0);
            Function<Integer, Double> func = seg -> this.get(seg, (double)segments, scale, dist, time)
                  * (double)FiskMath.lerp(scale0, scale1, (float)seg.intValue() / segments);

            for (int seg = 0; (float)seg < segments; seg++) {
               double l0 = length * (double)seg / (double)segments;
               double l1 = length * (double)(seg + 1) / (double)segments;
               double d0 = func.apply(seg);
               double d1 = func.apply(seg + 1);
               double w0 = w * d0;
               double w1 = w * d1;
               double h0 = h * d0;
               double h1 = h * d1;
               float alpha0 = alpha * FiskMath.lerp(opacity0, opacity1, (float)seg / segments);
               float alpha1 = alpha * FiskMath.lerp(opacity0, opacity1, ((float)seg + 1.0F) / segments);
               tessellator.setColorRGBA_F((float)c.x, (float)c.y, (float)c.z, alpha0);
               tessellator.addVertexWithUV(w0, h0, l0, 1.0, (double)minV);
               tessellator.setColorRGBA_F((float)c.x, (float)c.y, (float)c.z, alpha1);
               tessellator.addVertexWithUV(w1, h1, l1, 1.0, (double)maxV);
               tessellator.addVertexWithUV(-w1, h1, l1, 0.0, (double)maxV);
               tessellator.setColorRGBA_F((float)c.x, (float)c.y, (float)c.z, alpha0);
               tessellator.addVertexWithUV(-w0, h0, l0, 0.0, (double)minV);
               tessellator.setColorRGBA_F((float)c.x, (float)c.y, (float)c.z, alpha1);
               tessellator.addVertexWithUV(-w1, -h1, l1, 0.0, (double)maxV);
               tessellator.addVertexWithUV(w1, -h1, l1, 1.0, (double)maxV);
               tessellator.setColorRGBA_F((float)c.x, (float)c.y, (float)c.z, alpha0);
               tessellator.addVertexWithUV(w0, -h0, l0, 1.0, (double)minV);
               tessellator.addVertexWithUV(-w0, -h0, l0, 0.0, (double)minV);
               tessellator.setColorRGBA_F((float)c.x, (float)c.y, (float)c.z, alpha1);
               tessellator.addVertexWithUV(-w1, h1, l1, 1.0, (double)maxV);
               tessellator.addVertexWithUV(-w1, -h1, l1, 0.0, (double)maxV);
               tessellator.setColorRGBA_F((float)c.x, (float)c.y, (float)c.z, alpha0);
               tessellator.addVertexWithUV(-w0, -h0, l0, 0.0, (double)minV);
               tessellator.addVertexWithUV(-w0, h0, l0, 1.0, (double)minV);
               tessellator.addVertexWithUV(w0, -h0, l0, 0.0, (double)minV);
               tessellator.setColorRGBA_F((float)c.x, (float)c.y, (float)c.z, alpha1);
               tessellator.addVertexWithUV(w1, -h1, l1, 0.0, (double)maxV);
               tessellator.addVertexWithUV(w1, h1, l1, 1.0, (double)maxV);
               tessellator.setColorRGBA_F((float)c.x, (float)c.y, (float)c.z, alpha0);
               tessellator.addVertexWithUV(w0, h0, l0, 1.0, (double)minV);
               if (seg == 0) {
                  tessellator.setColorRGBA_F((float)c.x, (float)c.y, (float)c.z, alpha0);
                  tessellator.addVertexWithUV(w0, -h0, 0.0, 0.0, 0.0);
                  tessellator.addVertexWithUV(w0, h0, 0.0, 0.0, 0.0);
                  tessellator.addVertexWithUV(-w0, h0, 0.0, 0.0, 0.0);
                  tessellator.addVertexWithUV(-w0, -h0, 0.0, 0.0, 0.0);
               } else if ((float)seg == segments - 1.0F) {
                  tessellator.setColorRGBA_F((float)c.x, (float)c.y, (float)c.z, alpha1);
                  tessellator.addVertexWithUV(-w1, h1, length, 0.0, 0.0);
                  tessellator.addVertexWithUV(w1, h1, length, 0.0, 0.0);
                  tessellator.addVertexWithUV(w1, -h1, length, 0.0, 0.0);
                  tessellator.addVertexWithUV(-w1, -h1, length, 0.0, 0.0);
               }
            }
         } else {
            if (this.core != null && !this.core.isAdditive()) {
               additive = false;
            }

            double w0 = w * (double)scale0;
            double w1 = w * (double)scale1;
            double h0 = h * (double)scale0;
            double h1 = h * (double)scale1;
            tessellator.setColorRGBA_F((float)c.x, (float)c.y, (float)c.z, alpha * opacity1);
            tessellator.addVertexWithUV(-w1, h1, dist, 0.0, 0.0);
            tessellator.addVertexWithUV(w1, h1, dist, 0.0, 0.0);
            tessellator.addVertexWithUV(w1, -h1, dist, 0.0, 0.0);
            tessellator.addVertexWithUV(-w1, -h1, dist, 0.0, 0.0);
            tessellator.setColorRGBA_F((float)c.x, (float)c.y, (float)c.z, alpha * opacity0);
            tessellator.addVertexWithUV(w0, -h0, 0.0, 0.0, 0.0);
            tessellator.addVertexWithUV(w0, h0, 0.0, 0.0, 0.0);
            tessellator.addVertexWithUV(-w0, h0, 0.0, 0.0, 0.0);
            tessellator.addVertexWithUV(-w0, -h0, 0.0, 0.0, 0.0);
            tessellator.setColorRGBA_F((float)c.x, (float)c.y, (float)c.z, alpha * opacity0);
            tessellator.addVertexWithUV(w0, h0, 0.0, 1.0, (double)minV);
            tessellator.setColorRGBA_F((float)c.x, (float)c.y, (float)c.z, alpha * opacity1);
            tessellator.addVertexWithUV(w1, h1, dist, 1.0, (double)maxV);
            tessellator.addVertexWithUV(-w1, h1, dist, 0.0, (double)maxV);
            tessellator.setColorRGBA_F((float)c.x, (float)c.y, (float)c.z, alpha * opacity0);
            tessellator.addVertexWithUV(-w0, h0, 0.0, 0.0, (double)minV);
            tessellator.setColorRGBA_F((float)c.x, (float)c.y, (float)c.z, alpha * opacity1);
            tessellator.addVertexWithUV(-w1, -h1, dist, 0.0, (double)maxV);
            tessellator.addVertexWithUV(w1, -h1, dist, 1.0, (double)maxV);
            tessellator.setColorRGBA_F((float)c.x, (float)c.y, (float)c.z, alpha * opacity0);
            tessellator.addVertexWithUV(w0, -h0, 0.0, 1.0, (double)minV);
            tessellator.addVertexWithUV(-w0, -h0, 0.0, 0.0, (double)minV);
            tessellator.setColorRGBA_F((float)c.x, (float)c.y, (float)c.z, alpha * opacity1);
            tessellator.addVertexWithUV(-w1, h1, dist, 1.0, (double)maxV);
            tessellator.addVertexWithUV(-w1, -h1, dist, 0.0, (double)maxV);
            tessellator.setColorRGBA_F((float)c.x, (float)c.y, (float)c.z, alpha * opacity0);
            tessellator.addVertexWithUV(-w0, -h0, 0.0, 0.0, (double)minV);
            tessellator.addVertexWithUV(-w0, h0, 0.0, 1.0, (double)minV);
            tessellator.addVertexWithUV(w0, -h0, 0.0, 0.0, (double)minV);
            tessellator.setColorRGBA_F((float)c.x, (float)c.y, (float)c.z, alpha * opacity1);
            tessellator.addVertexWithUV(w1, -h1, dist, 0.0, (double)maxV);
            tessellator.addVertexWithUV(w1, h1, dist, 1.0, (double)maxV);
            tessellator.setColorRGBA_F((float)c.x, (float)c.y, (float)c.z, alpha * opacity0);
            tessellator.addVertexWithUV(w0, h0, 0.0, 1.0, (double)minV);
            tessellator.setColorRGBA_F((float)c.x, (float)c.y, (float)c.z, alpha * opacity1);
            tessellator.addVertexWithUV(w1, -h1, dist, 0.0, 0.0);
            tessellator.addVertexWithUV(w1, h1, dist, 0.0, 0.0);
            tessellator.addVertexWithUV(-w1, h1, dist, 0.0, 0.0);
            tessellator.addVertexWithUV(-w1, -h1, dist, 0.0, 0.0);
            tessellator.setColorRGBA_F((float)c.x, (float)c.y, (float)c.z, alpha * opacity0);
            tessellator.addVertexWithUV(-w0, h0, 0.0, 0.0, 0.0);
            tessellator.addVertexWithUV(w0, h0, 0.0, 0.0, 0.0);
            tessellator.addVertexWithUV(w0, -h0, 0.0, 0.0, 0.0);
            tessellator.addVertexWithUV(-w0, -h0, 0.0, 0.0, 0.0);
            tessellator.setColorRGBA_F((float)c.x, (float)c.y, (float)c.z, alpha * opacity1);
            tessellator.addVertexWithUV(-w1, h1, dist, 0.0, (double)maxV);
            tessellator.addVertexWithUV(w1, h1, dist, 1.0, (double)maxV);
            tessellator.setColorRGBA_F((float)c.x, (float)c.y, (float)c.z, alpha * opacity0);
            tessellator.addVertexWithUV(w0, h0, 0.0, 1.0, (double)minV);
            tessellator.addVertexWithUV(-w0, h0, 0.0, 0.0, (double)minV);
            tessellator.addVertexWithUV(w0, -h0, 0.0, 1.0, (double)minV);
            tessellator.setColorRGBA_F((float)c.x, (float)c.y, (float)c.z, alpha * opacity1);
            tessellator.addVertexWithUV(w1, -h1, dist, 1.0, (double)maxV);
            tessellator.addVertexWithUV(-w1, -h1, dist, 0.0, (double)maxV);
            tessellator.setColorRGBA_F((float)c.x, (float)c.y, (float)c.z, alpha * opacity0);
            tessellator.addVertexWithUV(-w0, -h0, 0.0, 0.0, (double)minV);
            tessellator.addVertexWithUV(-w0, -h0, 0.0, 0.0, (double)minV);
            tessellator.setColorRGBA_F((float)c.x, (float)c.y, (float)c.z, alpha * opacity1);
            tessellator.addVertexWithUV(-w1, -h1, dist, 0.0, (double)maxV);
            tessellator.addVertexWithUV(-w1, h1, dist, 1.0, (double)maxV);
            tessellator.setColorRGBA_F((float)c.x, (float)c.y, (float)c.z, alpha * opacity0);
            tessellator.addVertexWithUV(-w0, h0, 0.0, 1.0, (double)minV);
            tessellator.setColorRGBA_F((float)c.x, (float)c.y, (float)c.z, alpha * opacity1);
            tessellator.addVertexWithUV(w1, h1, dist, 1.0, (double)maxV);
            tessellator.addVertexWithUV(w1, -h1, dist, 0.0, (double)maxV);
            tessellator.setColorRGBA_F((float)c.x, (float)c.y, (float)c.z, alpha * opacity0);
            tessellator.addVertexWithUV(w0, -h0, 0.0, 0.0, (double)minV);
            tessellator.addVertexWithUV(w0, h0, 0.0, 1.0, (double)minV);
         }

         tessellator.draw(pose, buffers.getBuffer(SHRenderTypes.heroEffect(TEXTURE, true, additive, false, depthMask, true)));
      }

      pose.popPose();
   }

   private double get(int seg, double segments, float scale, double length, float time) {
      return 1.0
         + Math.max(
            Math.sin(((double)time * this.pulse.getFrequency() - (double)seg / segments * length / (double)scale / 16.0) / this.pulse.getLength())
               * this.pulse.getSize(),
            0.0
         );
   }

   /**
    * Port: o estado de GL (mistura aditiva, luz cheia, sombreado suave, a textura do feixe) vai no RenderType de cada
    * camada (SHRenderTypes.heroEffect na passada de brilho, com cull, como o efeito lines deixava).
    */
   @Override
   public void preRender(PoseStack pose, boolean isAlreadyLit) {
   }

   @Override
   public void postRender(PoseStack pose, boolean isAlreadyLit) {
   }

   @Override
   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      if (name.equals("spin") && next == JsonToken.NUMBER) {
         this.spin = (float)in.nextDouble();
      } else if (name.equals("pulse")) {
         this.pulse = Pulse.read(in);
      } else if (name.equals("core")) {
         this.core = CoreRender.read(in);
      } else if (name.equals("bloom")) {
         this.bloom = Bloom.read(in);
      } else {
         in.skipValue();
      }
   }
}
