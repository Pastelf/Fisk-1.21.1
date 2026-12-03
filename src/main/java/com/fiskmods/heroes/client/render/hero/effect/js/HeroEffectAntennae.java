package com.fiskmods.heroes.client.render.hero.effect.js;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.model.shape.ShapeRenderer;
import com.fiskmods.heroes.client.pack.js.hero.AnchorHolder;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.pack.json.hero.SlotType;
import com.fiskmods.heroes.client.render.hero.HeroRendererJS;
import com.fiskmods.heroes.mapper.Accessor;
import com.mojang.blaze3d.vertex.PoseStack;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraft.world.entity.Entity;

/** As antenas: uma tira em segmentos que se curva para a frente, com a textura da própria peça. */
public class HeroEffectAntennae extends HeroEffectJS {
   public final AnchorHolder anchor = new AnchorHolder(BodyPart.HEAD);
   @Accessor.Desc("The cumulative angle in degrees that the antennae will bend forward by.")
   public float angle;
   @Accessor.Desc("How far back from the base of the forehead that these antennae will render, in pixels.")
   public float offset;
   public float opacity = 1.0F;
   private int segments = 8;
   /** Port: o ângulo com que as formas foram montadas (no original, no load(); mudar o angle depois não as dobra). */
   private float builtAngle;
   private boolean loaded;

   @Accessor.ParamNames({"segments"})
   @Accessor.ParamDescs({"The number of segments"})
   @Accessor.Desc("Sets how many segments make up these antennae, i.e. how many \"bends\" they will have.\n\nCan only be invoked during the init() phase.")
   public HeroEffectJS setSegments(int segments) {
      this.assertInit("setSegments");
      this.segments = segments;
      return this;
   }

   @Override
   public void render() {
      if (this.opacity > 0.0F && this.loaded) {
         super.render();
      }
   }

   @Override
   protected void load(ResourceProvider manager) throws IOException {
      if (this.segments > 0) {
         this.builtAngle = this.angle;
         this.loaded = true;
      }
   }

   @Override
   protected boolean shouldRenderLast() {
      return this.opacity < 1.0F;
   }

   @Override
   protected HeroEffectRenderer createRenderer() {
      return new HeroEffectAntennae.Renderer(this);
   }

   private static class Renderer extends HeroEffectRenderer {
      /**
       * Port: as formas eram montadas no load() e guardadas no efeito; aqui ficam no Renderer (só do cliente), montadas
       * na primeira vez para cada número de segmentos e ângulo.
       */
      private static final Map<Long, ShapeRenderer> SHAPES = new HashMap<>();
      private final AnchorHolder anchor;
      private final ShapeRenderer antennae;
      private final float offset;
      private final float opacity;

      private Renderer(HeroEffectAntennae effect) {
         this.anchor = new AnchorHolder(effect.anchor);
         this.antennae = SHAPES.computeIfAbsent(
            (long)effect.segments << 32 | Float.floatToIntBits(effect.builtAngle) & 0xFFFFFFFFL, k -> build(effect.segments, effect.builtAngle)
         );
         this.offset = effect.offset;
         this.opacity = effect.opacity;
      }

      static ShapeRenderer build(int segments, float angle) {
         ShapeRenderer[] shapes = new ShapeRenderer[segments];
         float a = (float)Math.toRadians(angle / segments);
         float f = 8.0F / segments;

         for (int i = 0; i < segments; i++) {
            int texX = 56;
            float texY = 8.0F - f * i;
            shapes[i] = new ShapeRenderer(64, 64);
            shapes[i].startBuildingQuads();
            shapes[i].addVertex(4.0F, -f, 0.0F, texX, texY - f);
            shapes[i].addVertex(4.0F, 0.0F, 0.0F, texX, texY);
            shapes[i].addVertex(-4.0F, 0.0F, 0.0F, texX + 8, texY);
            shapes[i].addVertex(-4.0F, -f, 0.0F, texX + 8, texY - f);
            shapes[i].build();
            shapes[i].rotateAngleX = a;
            if (i > 0) {
               shapes[i].rotationPointY = -f;
               shapes[i - 1].addChild(shapes[i]);
            }
         }

         return shapes[0];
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
            this.pushAlpha(this.opacity, true, true);
            AbstractHeroEffectPositioned.Renderer.renderAnchored(this.anchor, model, entity, false, postRender -> {
               EffectRenderState s = state();
               PoseStack pose = s.pose;
               this.pushTexture();
               renderer.bindDefaultTexture(pass);
               if (s.alpha > 0.0F) {
                  pose.pushPose();
                  postRender.run();
                  AbstractHeroEffectPositioned.Renderer.postRenderOffset(this.anchor, pose, false, scale);
                  pose.translate(0.0F, -8.0F * scale, -this.offset * scale);
                  this.antennae.render(pose, s.buffers.getBuffer(s.renderType()), s.packedLight(), s.overlay, s.color(), scale);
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
