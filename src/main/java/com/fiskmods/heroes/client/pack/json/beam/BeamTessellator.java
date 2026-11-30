package com.fiskmods.heroes.client.pack.json.beam;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import it.unimi.dsi.fastutil.floats.FloatArrayList;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;

/**
 * Port: imita o Tessellator do 1.7.10 (a cor fica valendo até a próxima troca, e cada addVertex usa a última cor), para
 * o desenho dos feixes ficar igual ao original. Os vértices ficam guardados até o draw, porque o estado de GL que valia
 * era o da hora do draw (o original às vezes trocava a mistura entre o startDrawingQuads e o draw); o draw recebe o
 * VertexConsumer do RenderType desse estado. Escreve no formato NEW_ENTITY dos RenderTypes de efeito
 * (SHRenderTypes.heroEffect), com luz cheia e sem overlay, como o GL_LIGHTING desligado e o lightmap no máximo.
 */
final class BeamTessellator {
   private final FloatArrayList vertices = new FloatArrayList();
   private float red = 1.0F;
   private float green = 1.0F;
   private float blue = 1.0F;
   private float alpha = 1.0F;

   void startDrawingQuads() {
      this.vertices.clear();
   }

   void setColorRGBA_F(float r, float g, float b, float a) {
      this.red = r;
      this.green = g;
      this.blue = b;
      this.alpha = Math.max(0.0F, Math.min(a, 1.0F));
   }

   void addVertexWithUV(double x, double y, double z, double u, double v) {
      this.vertices.add((float)x);
      this.vertices.add((float)y);
      this.vertices.add((float)z);
      this.vertices.add((float)u);
      this.vertices.add((float)v);
      this.vertices.add(this.red);
      this.vertices.add(this.green);
      this.vertices.add(this.blue);
      this.vertices.add(this.alpha);
   }

   void addVertex(double x, double y, double z) {
      this.addVertexWithUV(x, y, z, 0.0, 0.0);
   }

   /** Quantos vértices estão guardados. */
   int size() {
      return this.vertices.size() / 9;
   }

   void draw(PoseStack pose, VertexConsumer consumer) {
      PoseStack.Pose last = pose.last();
      float[] v = this.vertices.elements();
      for (int i = 0, n = this.vertices.size(); i < n; i += 9) {
         consumer.addVertex(last, v[i], v[i + 1], v[i + 2])
            .setColor(v[i + 5], v[i + 6], v[i + 7], v[i + 8])
            .setUv(v[i + 3], v[i + 4])
            .setOverlay(OverlayTexture.NO_OVERLAY)
            .setLight(LightTexture.FULL_BRIGHT)
            .setNormal(last, 0.0F, 1.0F, 0.0F);
      }

      this.vertices.clear();
   }
}
