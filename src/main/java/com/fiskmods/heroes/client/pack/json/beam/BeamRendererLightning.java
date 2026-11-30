package com.fiskmods.heroes.client.pack.json.beam;

import com.fiskmods.heroes.client.pack.json.JsonHelper;
import com.fiskmods.heroes.common.RandFunc;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.function.BiFunction;
import com.fiskmods.heroes.client.SHRenderHooks;
import com.fiskmods.heroes.client.render.SHRenderTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** O feixe "raio": segmentos em zigue-zague que mudam com o tempo, com brilho em camadas e núcleo. */
public class BeamRendererLightning implements IBeamRenderer {
   private RandFunc rand = new RandFunc();
   private int amount = 1;
   private double intensity = 1.0;
   private double changeRate = 0.5;
   private float[] bounds;
   private BiFunction<Double, Float, Integer> segments = (dist, scale) -> 3;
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
      double dist = src.distanceTo(dst);
      float alpha = 1.0F;
      float bScale = 1.0F;
      int segs = this.segments.apply(dist, scale * 16.0F);
      int layers = 3 + IBeamRenderer.ambientOcclusion() * 4;
      pose.pushPose();
      pose.translate(-src.x, -src.y, -src.z);
      SHRenderHooks.faceVec(pose, dst, src);
      pose.mulPose(Axis.XP.rotationDegrees(90.0F));
      if (this.bloom != null) {
         layers = Math.max(Mth.floor((double)layers * this.bloom.getQuality()), 2);
         alpha = 1.0F / (float)layers * this.bloom.getStrength();
         if (this.bloom.scaleToSize()) {
            bScale = Math.min(width, height);
         }
      } else {
         layers = 1;
      }

      this.rand.set(seed, (long)IBeamRenderer.ticksExisted(anchor), this.changeRate);

      for (int i = 0; i < this.amount; i++) {
         Vec3 segSrc = Vec3.ZERO;

         for (int seg = 0; seg < segs; seg++) {
            Vec3 segDst;
            if (seg < segs - 1) {
               float f = (float)((Math.PI / 2) * this.intensity * (1.0 - (double)seg / (double)segs) / dist);
               segDst = new Vec3(0.0, (double)(seg + 1) * dist / (double)segs, 0.0)
                  .xRot(this.rand.next() * f)
                  .zRot(this.rand.next() * f);
            } else {
               segDst = new Vec3(0.0, dist, 0.0);
            }

            if (this.bounds != null) {
               float w = (width / beamScale + height / beamScale) / 2.0F * scale;
               segDst = new Vec3(Mth.clamp(segDst.x, (double)(-this.bounds[0] * w), (double)(this.bounds[0] * w)), segDst.y, segDst.z);
               segDst = new Vec3(segDst.x, segDst.y, Mth.clamp(segDst.z, (double)(-this.bounds[1] * w), (double)(this.bounds[1] * w)));
            }

            segDst = new Vec3(segDst.x, Mth.clamp(segDst.y, 0.0, dist), segDst.z); // Port: o Vec3 da 1.21 é imutável
            double segLength = segSrc.distanceTo(segDst);
            double d0 = FiskMath.lerp((double)scale0, (double)scale1, (double)seg / (double)segs);
            double d1 = FiskMath.lerp((double)scale0, (double)scale1, ((double)seg + 1.0) / (double)segs);
            pose.pushPose();
            pose.translate(segSrc.x, segSrc.y, segSrc.z);
            SHRenderHooks.faceVec(pose, segSrc, segDst);

            for (int layer = 1; layer <= layers; layer++) {
               double length = segLength;
               double size = 0.0;
               float a = alpha;
               Vec3 c = color;
               if (layer >= layers) {
                  depthMask = true;
                  if (this.core == null) {
                     break;
                  }

                  if (!this.core.isAdditive()) {
                     additive = false;
                  }

                  length = segLength + size * (double)scale / 2.0;
                  c = SHRenderHelper.getColorFromHex(this.core.getColor());
                  a = 1.0F;
               } else {
                  depthMask = false;
                  size = Math.pow((double)layer / (double)layers, this.bloom.getDropoff()) * this.bloom.getSpread();
               }

               double w = ((double)width + size * (double)bScale) * (double)scale / 2.0;
               double h = ((double)height + size * (double)bScale) * (double)scale / 2.0;
               double w0 = w * d0;
               double w1 = w * d1;
               double h0 = h * d0;
               double h1 = h * d1;
               tessellator.startDrawingQuads();
               tessellator.setColorRGBA_F((float)c.x, (float)c.y, (float)c.z, a * opacity0);
               tessellator.addVertex(w0, h0, 0.0);
               tessellator.setColorRGBA_F((float)c.x, (float)c.y, (float)c.z, a * opacity1);
               tessellator.addVertex(w, h, length);
               tessellator.addVertex(-w, h, length);
               tessellator.setColorRGBA_F((float)c.x, (float)c.y, (float)c.z, a * opacity0);
               tessellator.addVertex(-w0, h0, 0.0);
               tessellator.setColorRGBA_F((float)c.x, (float)c.y, (float)c.z, a * opacity1);
               tessellator.addVertex(-w, -h, length);
               tessellator.addVertex(w, -h, length);
               tessellator.setColorRGBA_F((float)c.x, (float)c.y, (float)c.z, a * opacity0);
               tessellator.addVertex(w0, -h0, 0.0);
               tessellator.addVertex(-w0, -h0, 0.0);
               tessellator.setColorRGBA_F((float)c.x, (float)c.y, (float)c.z, a * opacity1);
               tessellator.addVertex(-w, h, length);
               tessellator.addVertex(-w, -h, length);
               tessellator.setColorRGBA_F((float)c.x, (float)c.y, (float)c.z, a * opacity0);
               tessellator.addVertex(-w0, -h0, 0.0);
               tessellator.addVertex(-w0, h0, 0.0);
               tessellator.addVertex(w0, -h0, 0.0);
               tessellator.setColorRGBA_F((float)c.x, (float)c.y, (float)c.z, a * opacity1);
               tessellator.addVertex(w, -h, length);
               tessellator.addVertex(w, h, length);
               tessellator.setColorRGBA_F((float)c.x, (float)c.y, (float)c.z, a * opacity0);
               tessellator.addVertex(w0, h0, 0.0);
               if (layer >= layers || seg == 0) {
                  tessellator.addVertex(w0, -h0, 0.0);
                  tessellator.addVertex(w0, h0, 0.0);
                  tessellator.addVertex(-w0, h0, 0.0);
                  tessellator.addVertex(-w0, -h0, 0.0);
               }

               if (layer >= layers || seg == segs - 1) {
                  tessellator.setColorRGBA_F((float)c.x, (float)c.y, (float)c.z, a * opacity1);
                  tessellator.addVertex(-w, h, length);
                  tessellator.addVertex(w, h, length);
                  tessellator.addVertex(w, -h, length);
                  tessellator.addVertex(-w, -h, length);
               }

               if (layer >= layers) {
                  tessellator.setColorRGBA_F((float)c.x, (float)c.y, (float)c.z, a * opacity0);
                  tessellator.addVertex(-w, h, 0.0);
                  tessellator.addVertex(w, h, 0.0);
                  tessellator.addVertex(w, -h, 0.0);
                  tessellator.addVertex(-w, -h, 0.0);
                  tessellator.setColorRGBA_F((float)c.x, (float)c.y, (float)c.z, a * opacity1);
                  tessellator.addVertex(w, -h, length);
                  tessellator.addVertex(w, h, length);
                  tessellator.addVertex(-w, h, length);
                  tessellator.addVertex(-w, -h, length);
               }

               tessellator.draw(pose, buffers.getBuffer(SHRenderTypes.heroEffect(SHRenderTypes.whiteTexture(), true, additive, false, depthMask, true)));
               if (layer >= layers && !this.core.isAdditive()) {
                  additive = true;
               }
            }

            pose.popPose();
            segSrc = segDst;
         }
      }

      pose.popPose();
   }

   /**
    * Port: o espelho (escala -1) continua aqui; o resto do estado de GL (mistura aditiva, luz cheia, sem textura, sombreado
    * suave) vai no RenderType de cada camada (SHRenderTypes.heroEffect com a textura branca, na passada de brilho).
    */
   @Override
   public void preRender(PoseStack pose, boolean isAlreadyLit) {
      pose.pushPose();
      pose.scale(-1.0F, -1.0F, -1.0F);
   }

   @Override
   public void postRender(PoseStack pose, boolean isAlreadyLit) {
      pose.popPose();
   }

   @Override
   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      if (name.equals("amount") && next == JsonToken.NUMBER) {
         this.amount = (int)in.nextDouble();
      } else if (name.equals("segments")) {
         if (next == JsonToken.NUMBER) {
            int i = (int)in.nextDouble();
            this.segments = (dist, scale) -> 3; // assim no original: o número lido não é usado
         } else if (next == JsonToken.BEGIN_OBJECT) {
            int min = 3;
            double spacing = 3.0;
            in.beginObject();

            while (in.hasNext()) {
               if (in.peek() == JsonToken.NAME) {
                  name = in.nextName();
                  if (name.equals("min") && in.peek() == JsonToken.NUMBER) {
                     min = (int)in.nextDouble();
                     continue;
                  }

                  if (name.equals("spacing") && in.peek() == JsonToken.NUMBER) {
                     spacing = in.nextDouble();
                     continue;
                  }
               }

               in.skipValue();
            }

            in.endObject();
            int i = min;
            double d = spacing;
            this.segments = (dist, scale) -> Math.max(Mth.floor(dist / d / (double)scale.floatValue()), i);
         } else {
            in.skipValue();
         }
      } else if (name.equals("intensity") && next == JsonToken.NUMBER) {
         this.intensity = in.nextDouble();
      } else if (name.equals("changeRate") && next == JsonToken.NUMBER) {
         this.changeRate = in.nextDouble();
      } else if (name.equals("bounds") && next == JsonToken.BEGIN_ARRAY) {
         this.bounds = JsonHelper.readArray(in, new float[2], f -> f);
      } else if (name.equals("core")) {
         this.core = CoreRender.read(in);
      } else if (name.equals("bloom")) {
         this.bloom = Bloom.read(in);
      } else {
         in.skipValue();
      }
   }
}
