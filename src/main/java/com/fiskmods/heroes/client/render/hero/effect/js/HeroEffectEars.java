package com.fiskmods.heroes.client.render.hero.effect.js;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.model.shape.ShapeRenderer;
import com.fiskmods.heroes.client.pack.js.hero.AnchorHolder;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.pack.json.hero.SlotType;
import com.fiskmods.heroes.client.render.hero.HeroRendererJS;
import com.fiskmods.heroes.mapper.Accessor;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.world.entity.Entity;

/** As orelhas (de gato, de morcego...) dos dois lados da cabeça, com a textura da própria peça. */
public class HeroEffectEars extends HeroEffectJS {
   public final AnchorHolder anchor = new AnchorHolder(BodyPart.HEAD);
   @Accessor.Desc("The angle at which the ears angle outwards, in degrees.")
   public float angle;
   @Accessor.Desc("How far the ears stick into the head.")
   public float inset;
   public float opacity = 1.0F;

   @Override
   public void render() {
      if (this.opacity > 0.0F) {
         super.render();
      }
   }

   @Override
   protected boolean shouldRenderLast() {
      return this.opacity < 1.0F;
   }

   @Override
   protected HeroEffectRenderer createRenderer() {
      return new HeroEffectEars.Renderer(this);
   }

   private static class Renderer extends HeroEffectRenderer {
      /**
       * Port: as formas eram estáticas de HeroEffectEars, montadas no load(); aqui ficam no Renderer (só do cliente),
       * montadas na primeira vez, para a classe que os scripts veem não carregar o ShapeRenderer no servidor.
       */
      private static ShapeRenderer[] rightEar;
      private static ShapeRenderer[] leftEar;
      private final AnchorHolder anchor;
      private final float angle;
      private final float inset;
      private final float opacity;

      public Renderer(HeroEffectEars effect) {
         this.anchor = new AnchorHolder(effect.anchor);
         this.angle = effect.angle;
         this.inset = effect.inset;
         this.opacity = effect.opacity;
      }

      private static void build() {
         if (rightEar == null) {
            rightEar = new ShapeRenderer[]{new ShapeRenderer(64, 64), new ShapeRenderer(64, 64)};
            leftEar = new ShapeRenderer[]{new ShapeRenderer(64, 64), new ShapeRenderer(64, 64)};

            for (int glint = 0; glint < 2; glint++) {
               int texXR = 24;
               int texYR = 0;
               int texXL = 32;
               int texYL = 0;
               if (glint == 1) {
                  texXR = 32;
                  texYR = 8;
                  texXL = 48;
                  texYL = 8;
               }

               rightEar[glint].startBuildingQuads();
               rightEar[glint].addVertex(0.0F, 0.0F, 8.0F, texXR, texYR);
               rightEar[glint].addVertex(0.0F, 8.0F, 8.0F, texXR, texYR + 8);
               rightEar[glint].addVertex(0.0F, 8.0F, 0.0F, texXR + 8, texYR + 8);
               rightEar[glint].addVertex(0.0F, 0.0F, 0.0F, texXR + 8, texYR);
               rightEar[glint].build();
               leftEar[glint].startBuildingQuads();
               leftEar[glint].addVertex(0.0F, 8.0F, 0.0F, texXL, texYL + 8);
               leftEar[glint].addVertex(0.0F, 8.0F, 8.0F, texXL + 8, texYL + 8);
               leftEar[glint].addVertex(0.0F, 0.0F, 8.0F, texXL + 8, texYL);
               leftEar[glint].addVertex(0.0F, 0.0F, 0.0F, texXL, texYL);
               leftEar[glint].build();
            }
         }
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
         if ((!hand || this.anchor.is(BodyPart.RIGHT_ARM)) && renderer.isPassTextured(pass)) {
            build();
            this.pushAlpha(this.opacity, true, true);
            AbstractHeroEffectPositioned.Renderer.renderAnchored(this.anchor, model, entity, false, postRender -> {
               EffectRenderState s = state();
               PoseStack pose = s.pose;
               int glint = pass == 2 ? 1 : 0;
               this.pushTexture();
               renderer.bindDefaultTexture(pass);
               if (s.alpha > 0.0F) {
                  var buffer = s.buffers.getBuffer(s.renderType());
                  pose.pushPose();
                  postRender.run();
                  pose.pushPose();
                  AbstractHeroEffectPositioned.Renderer.postRenderOffset(this.anchor, pose, false, scale);
                  pose.translate(-0.251F + this.inset, -0.5F, -0.25F);
                  pose.mulPose(Axis.YP.rotationDegrees(-this.angle));
                  rightEar[glint].render(pose, buffer, s.packedLight(), s.overlay, s.color(), scale);
                  pose.popPose();
                  AbstractHeroEffectPositioned.Renderer.postRenderOffset(this.anchor, pose, true, scale);
                  pose.translate(0.251F - this.inset, -0.5F, -0.25F);
                  pose.mulPose(Axis.YP.rotationDegrees(this.angle));
                  leftEar[glint].render(pose, buffer, s.packedLight(), s.overlay, s.color(), scale);
                  pose.popPose();
               }

               this.popTexture();
            });
            this.popAlpha();
         }
      }

      @Override
      protected boolean shouldIgnoreAnchorFP() {
         return this.anchor.shouldIgnoreAnchor();
      }
   }
}
