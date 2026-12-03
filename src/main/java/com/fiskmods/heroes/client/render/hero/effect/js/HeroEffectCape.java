package com.fiskmods.heroes.client.render.hero.effect.js;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.pack.js.hero.HolderAccess;
import com.fiskmods.heroes.client.pack.js.hero.MeshHolder;
import com.fiskmods.heroes.client.pack.js.mesh.Mesh;
import com.fiskmods.heroes.client.pack.js.mesh.MeshResolution;
import com.fiskmods.heroes.client.pack.js.mesh.MeshVertex;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.pack.json.hero.MultiTexture;
import com.fiskmods.heroes.client.pack.json.hero.SlotType;
import com.fiskmods.heroes.client.render.Cape;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.client.render.hero.HeroRendererJS;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.mapper.Accessor;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Vector3f;

/**
 * A capa: uma malha (MESH) presa nas costas (ou noutra parte do corpo), que cai e tremula com a física da capa (Cape).
 * Port: o desenho era o CapeRenderHandler.renderCape (com o ShapeFactory, que juntava os quads, copiava para o verso
 * com a textura deslocada e o sentido invertido, e calculava a normal de cada quad); aqui fica no Renderer, que escreve
 * direto no buffer do EffectRenderState. O Point3f virou o Vector3f do JOML.
 */
public class HeroEffectCape extends HeroEffectJS {
   private MeshHolder meshHolder;
   public final MultiTexture texture = MultiTexture.undefined();
   private BodyPart anchor = BodyPart.BODY;
   private final Vector3f offset = new Vector3f();
   @Accessor.Desc("Used for \"freezing\" the cape in a rigid, non-moving state. 1.0 = fully rigid.")
   public float rigid;
   @Accessor.Desc("How long this cape should be, in pixels.")
   public float length = 24.0F;
   @Accessor.Desc("How wide this cape should be, in pixels.")
   public float width = 14.0F;
   public float opacity = 1.0F;

   @Accessor.ParamNames({"mesh"})
   @Accessor.ParamDescs({"The mesh resource object"})
   @Accessor.Desc("Sets the mesh to render.")
   public HeroEffectJS setMesh(MeshHolder mesh) {
      this.meshHolder = mesh;
      return this;
   }

   @Accessor.ParamNames({"bodyPart"})
   @Accessor.ParamDescs({"The body part"})
   @Accessor.Desc("Sets this effect to be anchored to the given body part.")
   public HeroEffectJS setAnchor(String s) {
      this.anchor = BodyPart.getOrDefault(s, BodyPart.BODY);
      return this;
   }

   public HeroEffectJS setOffset(float x, float y, float z) {
      this.offset.set(x, y, z);
      return this;
   }

   @Override
   public void render() {
      // Port: também confere se a malha carregou (no original, uma malha com erro quebrava o render a cada quadro).
      if (this.opacity > 0.0F && this.meshHolder != null && this.meshHolder.isLoaded()) {
         super.render();
      }
   }

   @Override
   protected boolean shouldRenderLast() {
      return this.opacity < 1.0F;
   }

   @Override
   protected HeroEffectRenderer createRenderer() {
      return new HeroEffectCape.Renderer(this);
   }

   private static class Renderer extends HeroEffectRenderer {
      private final MeshHolder meshHolder;
      private final MultiTexture texture;
      private final BodyPart anchor;
      private final Vector3f offset;
      private final float rigid;
      private final float length;
      private final float width;
      private final float opacity;

      public Renderer(HeroEffectCape effect) {
         this.meshHolder = effect.meshHolder;
         this.texture = MultiTexture.copy(effect.texture);
         this.anchor = effect.anchor;
         this.offset = new Vector3f(effect.offset);
         this.rigid = effect.rigid;
         this.length = effect.length;
         this.width = effect.width;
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
         if ((!hand || this.anchor == BodyPart.RIGHT_ARM) && (!HeroRenderer.Pass.isTexturePass(pass) || this.texture.hasTexture(pass))) {
            ModelPart r = this.anchor.getPart(model);
            EffectRenderState s = state();
            this.pushAlpha(this.opacity, true, true);
            s.pose.pushPose();
            s.pose.translate(-this.offset.x * scale, this.offset.y * scale, this.offset.z * scale);
            if (r.visible && !r.skipDraw) {
               this.pushTexture();
               renderer.bindTexture(entity, this.texture, pass);
               if (s.alpha > 0.0F) {
                  this.pushCull(true);
                  this.renderCape(s, r, entity);
                  this.popCull();
               }

               this.popTexture();
            }

            s.pose.popPose();
            this.popAlpha();
         }
      }

      /** Era o CapeRenderHandler.renderCape. */
      private void renderCape(EffectRenderState s, ModelPart r, Entity entity) {
         PoseStack pose = s.pose;
         MeshResolution res = new MeshResolution();
         float maxV = this.length / 32.0F;
         float maxU = this.width / 64.0F;
         HolderAccess.loadData(this.meshHolder, entity, this.width, this.length, res);
         float divs = Mesh.getWidth(res);
         float segs = Mesh.getLength(res);
         if (divs <= 0.0F) {
            divs = this.width / 2.0F;
         }

         if (segs <= 0.0F) {
            segs = this.length;
         }

         pose.pushPose();
         r.translateAndRotate(pose);
         pose.translate(0.0F, -0.02F, 0.1575F);
         Cape cape = Cape.get(entity);
         float angle = SHRenderHelper.interpolate(cape.angle, cape.prevAngle);
         float flare = SHRenderHelper.interpolate(cape.flare, cape.prevFlare);
         float curve = 0.0F;
         if (this.rigid < 1.0F) {
            curve = (float)Math.toRadians((double)((Mth.cos(SHRenderHelper.interpolate(cape.curve, cape.prevCurve) * 1.5F) - 1.0F) / segs * 40.0F)) * (1.0F - this.rigid);
            if (entity instanceof LivingEntity living) {
               float bodyAngle = Cape.getBodyAngle(living, Vars.SCALE.interpolate(entity), FiskHeroes.proxy.getRenderTick());
               angle = Mth.clamp(angle - bodyAngle, 0.0F, 160.0F);
               angle += Mth.sin(living.walkAnimation.speed(FiskHeroes.proxy.getRenderTick()) * 10.0F);
            }

            angle -= flare * flare * 10.0F - 6.0F;
            angle = FiskMath.rotLerp(angle, 6.0F, this.rigid);
            if (angle != 0.0F) {
               pose.mulPose(Axis.XP.rotationDegrees(angle));
            }
         } else {
            pose.mulPose(Axis.XP.rotationDegrees(6.0F));
         }

         float w = this.width * 0.0625F / 2.0F;
         float l = this.length * 0.0625F;
         List<float[]> quads = new ArrayList<>();

         for (float div = -divs; div < divs; div++) {
            float xp0 = div / divs;
            float xp1 = (div + 1.0F) / divs;
            MeshVertex p00 = HolderAccess.apply(this.meshHolder, xp0, 0.0F, w, l);
            MeshVertex p10 = HolderAccess.apply(this.meshHolder, xp1, 0.0F, w, l);
            float a = 0.0F;

            for (int seg = 0; (float)seg < segs; seg++) {
               float yp1 = ((float)seg + Math.min(segs - (float)seg, 1.0F)) / segs;
               MeshVertex p01 = HolderAccess.apply(this.meshHolder, xp0, yp1, w, l);
               MeshVertex p11 = HolderAccess.apply(this.meshHolder, xp1, yp1, w, l);
               a += curve;
               float cosa = Mth.cos(a);
               float sina = Mth.sin(a);
               float py01 = p01.vertY * cosa + p01.vertZ * sina;
               float py11 = p11.vertY * cosa + p11.vertZ * sina;
               p01.vertZ = p01.vertZ * cosa - p01.vertY * sina;
               p11.vertZ = p11.vertZ * cosa - p11.vertY * sina;
               p01.vertY = py01;
               p11.vertY = py11;
               quads.add(new float[]{-p00.vertX, p00.vertY, p00.vertZ, maxU * (xp0 + 1.0F) / 2.0F, maxV * (float)seg / segs});
               quads.add(new float[]{-p01.vertX, p01.vertY, p01.vertZ, maxU * (xp0 + 1.0F) / 2.0F, maxV * yp1});
               quads.add(new float[]{-p11.vertX, p11.vertY, p11.vertZ, maxU * (xp1 + 1.0F) / 2.0F, maxV * yp1});
               quads.add(new float[]{-p10.vertX, p10.vertY, p10.vertZ, maxU * (xp1 + 1.0F) / 2.0F, maxV * (float)seg / segs});
               p00.vertX = p01.vertX;
               p10.vertX = p11.vertX;
               p00.vertY = p01.vertY;
               p10.vertY = p11.vertY;
               p00.vertZ = p01.vertZ;
               p10.vertZ = p11.vertZ;
            }
         }

         // O verso: a mesma malha com a textura deslocada de maxU e o sentido invertido (o ShapeFactory.copy/addUV/flip).
         int front = quads.size();
         for (int i = 0; i < front; i += 4) {
            for (int j : new int[]{2, 1, 0, 3}) {
               float[] v = quads.get(i + j).clone();
               v[3] += maxU;
               quads.add(v);
            }
         }

         VertexConsumer buffer = s.buffers.getBuffer(s.renderType());
         PoseStack.Pose last = pose.last();
         int color = s.color();
         int light = s.packedLight();
         Vector3f normal = new Vector3f();
         for (int i = 0; i < quads.size(); i += 4) {
            computeNormal(quads.get(i), quads.get(i + 1), quads.get(i + 2), normal);
            for (int j = 0; j < 4; j++) {
               float[] v = quads.get(i + j);
               buffer.addVertex(last, v[0], v[1], v[2]).setColor(color).setUv(v[3], v[4]).setOverlay(s.overlay).setLight(light).setNormal(last, normal.x, normal.y, normal.z);
            }
         }

         pose.popPose();
      }

      /** Era o Vectors.computeNormals: (v2 − v1) × (v0 − v1), normalizado. */
      static void computeNormal(float[] v0, float[] v1, float[] v2, Vector3f dest) {
         Vector3f a = new Vector3f(v2[0] - v1[0], v2[1] - v1[1], v2[2] - v1[2]);
         Vector3f b = new Vector3f(v0[0] - v1[0], v0[1] - v1[1], v0[2] - v1[2]);
         a.cross(b, dest);
         if (dest.lengthSquared() > 0.0F) {
            dest.normalize();
         } else {
            dest.set(0.0F, 0.0F, 1.0F);
         }
      }
   }
}
