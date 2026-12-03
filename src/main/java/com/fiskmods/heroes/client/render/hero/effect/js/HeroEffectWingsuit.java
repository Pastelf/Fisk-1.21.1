package com.fiskmods.heroes.client.render.hero.effect.js;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.pack.json.hero.MultiTexture;
import com.fiskmods.heroes.client.pack.json.hero.SlotType;
import com.fiskmods.heroes.client.render.Mocap;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.client.render.hero.HeroRendererJS;
import com.fiskmods.heroes.common.Matrix;
import com.fiskmods.heroes.mapper.Accessor;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.Entity;
import org.joml.Vector3f;

/**
 * O traje planador: uma membrana entre cada braço e a lateral do corpo.
 * Port: o Tessellator (GL_TRIANGLES) virou o buffer do EffectRenderState, que desenha quads; cada triângulo vira um
 * quad com o último vértice repetido. O Point3f e o Vectors viraram o Vector3f do JOML.
 */
public class HeroEffectWingsuit extends HeroEffectJS {
   public final MultiTexture texture = MultiTexture.undefined();
   @Accessor.Desc("How unfolded this wingsuit is.")
   public float unfold = 1.0F;
   public float opacity = 1.0F;

   @Override
   public void render() {
      if (this.unfold > 0.0F && this.opacity > 0.0F) {
         super.render();
      }
   }

   @Override
   protected boolean shouldRenderLast() {
      return this.opacity < 1.0F;
   }

   @Override
   protected HeroEffectRenderer createRenderer() {
      return new HeroEffectWingsuit.Renderer(this);
   }

   private static class Renderer extends HeroEffectRenderer {
      private final MultiTexture texture;
      private final float unfold;
      private final float opacity;

      public Renderer(HeroEffectWingsuit effect) {
         this.texture = MultiTexture.copy(effect.texture);
         this.unfold = effect.unfold;
         this.opacity = effect.opacity;
      }

      @Override
      public void render(
         HeroRendererJS renderer,
         ModelBipedMultiLayer model,
         Entity entity,
         int pass,
         float f,
         float f1,
         float f2,
         float f3,
         float f4,
         float scale,
         boolean hand,
         SlotType slot,
         Runnable runnable
      ) {
         if (!hand && (!HeroRenderer.Pass.isTexturePass(pass) || this.texture.hasTexture(pass))) {
            this.pushCull(true);
            this.pushAlpha(this.opacity, true, true);
            this.pushTexture();
            renderer.bindTexture(entity, this.texture, pass);
            if (model.body.visible && !model.body.skipDraw && state().alpha > 0.0F) {
               this.renderSuit(model, scale);
            }

            this.popTexture();
            this.popAlpha();
            this.popCull();
         }
      }

      private void renderSuit(ModelBipedMultiLayer model, float scale) {
         EffectRenderState s = state();
         VertexConsumer buffer = s.buffers.getBuffer(s.renderType());
         PoseStack.Pose last = s.pose.last();
         int color = s.color();
         int light = s.packedLight();
         ModelPart[] arms = new ModelPart[]{model.rightArm, model.leftArm};
         Matrix m = new Matrix();
         float texW = 0.390625F;
         float texH = 0.5F;
         float f = texW;
         float u = 0.0F;
         Vector3f[] p = new Vector3f[]{new Vector3f(-4.0F, 17.0F, 0.0F), new Vector3f(4.0F, 17.0F, 0.0F)};
         computePoints(model.body, m, scale, p[0], p[1]);

         for (int i = 0; i < arms.length; i++) {
            int j = 1 - i * 2;
            Vector3f r1 = new Vector3f(j, -1.0F, 0.0F);
            Vector3f r2 = new Vector3f(j, 8.0F, 0.0F);
            computePoints(arms[i], m, scale, r1, r2);
            Vector3f n = computeNormal(r1, r2, p[i]);
            Vector3f nb = new Vector3f(n).negate();
            if (this.unfold < 1.0F) {
               Vector3f mid = new Vector3f(r2).add(p[i]).mul(0.5F);
               Vector3f rm = new Vector3f(r1).lerp(mid, this.unfold);
               float um = u + texW / 2.0F;
               this.triangle(buffer, last, color, light, s.overlay, n, r1, u, 0.0F, r2, u, texH, rm, um, texH);
               this.triangle(buffer, last, color, light, s.overlay, n, rm, um, texH, p[i], u + texW, texH, r1, u, 0.0F);
               u += f;
               um = u + texW / 2.0F;
               this.triangle(buffer, last, color, light, s.overlay, nb, rm, um, texH, r2, u, texH, r1, u, 0.0F);
               this.triangle(buffer, last, color, light, s.overlay, nb, r1, u, 0.0F, p[i], u + texW, texH, rm, um, texH);
            } else {
               this.triangle(buffer, last, color, light, s.overlay, n, r1, u, 0.0F, r2, u, texH, p[i], u + texW, texH);
               u += f;
               this.triangle(buffer, last, color, light, s.overlay, nb, p[i], u + texW, texH, r2, u, texH, r1, u, 0.0F);
            }

            u = texW;
            f *= -1.0F;
         }
      }

      /** Um triângulo do original, como um quad com o último vértice repetido. */
      private void triangle(
         VertexConsumer buffer,
         PoseStack.Pose last,
         int color,
         int light,
         int overlay,
         Vector3f n,
         Vector3f a,
         float ua,
         float va,
         Vector3f b,
         float ub,
         float vb,
         Vector3f c,
         float uc,
         float vc
      ) {
         vertex(buffer, last, color, light, overlay, n, a, ua, va);
         vertex(buffer, last, color, light, overlay, n, b, ub, vb);
         vertex(buffer, last, color, light, overlay, n, c, uc, vc);
         vertex(buffer, last, color, light, overlay, n, c, uc, vc);
      }

      private static void vertex(VertexConsumer buffer, PoseStack.Pose last, int color, int light, int overlay, Vector3f n, Vector3f p, float u, float v) {
         buffer.addVertex(last, p.x, p.y, p.z).setColor(color).setUv(u, v).setOverlay(overlay).setLight(light).setNormal(last, n.x, n.y, n.z);
      }

      /**
       * Leva os dois pontos (em pixels, no espaço da parte) para o espaço do modelo.
       * Port: o original ligava o showModel da parte antes do Mocap.capture (que pulava partes escondidas) e o deixava
       * desligado no fim (a variável que guardava o valor ficou sem uso, um resto da decompilação); o capture do port lê
       * a pose da parte e não olha a visibilidade, então isso saiu.
       */
      static void computePoints(ModelPart r, Matrix m, float scale, Vector3f p1, Vector3f p2) {
         p1.mul(scale);
         p2.mul(scale);
         m.push();
         Mocap.capture(r.storePose(), m, scale);
         m.transform(p1);
         m.transform(p2);
         m.pop();
      }

      /** Era o Vectors.computeNormals: (v2 − v1) × (v0 − v1), normalizado. */
      static Vector3f computeNormal(Vector3f v0, Vector3f v1, Vector3f v2) {
         Vector3f a = new Vector3f(v2).sub(v1);
         Vector3f b = new Vector3f(v0).sub(v1);
         Vector3f n = a.cross(b);
         return n.lengthSquared() < 1.0E-8F ? new Vector3f() : n.normalize();
      }
   }
}
