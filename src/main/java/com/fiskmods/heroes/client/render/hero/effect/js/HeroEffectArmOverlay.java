package com.fiskmods.heroes.client.render.hero.effect.js;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.pack.json.hero.MultiTexture;
import com.fiskmods.heroes.client.pack.json.hero.SlotType;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.client.render.hero.HeroRendererJS;
import com.fiskmods.heroes.mapper.Accessor;
import com.fiskmods.heroes.util.FiskMath;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.Entity;
import org.joml.Vector3f;

/**
 * Uma camada a mais sobre o braço (as lâminas, as manoplas...), que se desloca e gira conforme o progresso.
 * Port: o Point3f virou o Vector3f do JOML; a L2 do braço é filha dele e é desenhada junto (sem o sync()).
 */
public class HeroEffectArmOverlay extends HeroEffectJS {
   public final MultiTexture texture = MultiTexture.undefined();
   private HeroEffectArmOverlay.RenderSide renderSide = HeroEffectArmOverlay.RenderSide.RIGHT;
   private final Vector3f offset = new Vector3f();
   private final Vector3f rotation = new Vector3f();
   @Accessor.Desc("How far extended this overlay is. More specifically, as 'progress' approaches 1.0, the offset and rotation of the effect approaches those set by the setOffset() and setRotation() functions.")
   public float progress = 1.0F;
   public float opacity = 1.0F;

   @Accessor.ParamNames({"side"})
   @Accessor.Desc("Sets the side on which to render this overlay. Accepted values are \"LEFT\", \"RIGHT\", and \"BOTH\".")
   public HeroEffectJS setSide(String s) {
      this.renderSide = s.equals("BOTH")
         ? HeroEffectArmOverlay.RenderSide.BOTH
         : (s.equals("LEFT") ? HeroEffectArmOverlay.RenderSide.LEFT : HeroEffectArmOverlay.RenderSide.RIGHT);
      return this;
   }

   public HeroEffectJS setOffset(float x, float y, float z) {
      this.offset.set(x, y, z);
      return this;
   }

   public HeroEffectJS setRotation(float x, float y, float z) {
      this.rotation.set(x, y, z);
      return this;
   }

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
      return new HeroEffectArmOverlay.Renderer(this);
   }

   private static enum RenderSide {
      RIGHT,
      LEFT,
      BOTH;

      public boolean hasRight() {
         return this == RIGHT || this == BOTH;
      }

      public boolean hasLeft() {
         return this == LEFT || this == BOTH;
      }
   }

   private static class Renderer extends HeroEffectRenderer {
      private final MultiTexture texture;
      private final HeroEffectArmOverlay.RenderSide renderSide;
      private final Vector3f offset;
      private final Vector3f rotation;
      private final float progress;
      private final float opacity;

      public Renderer(HeroEffectArmOverlay effect) {
         this.texture = MultiTexture.copy(effect.texture);
         this.renderSide = effect.renderSide;
         this.offset = new Vector3f(effect.offset);
         this.rotation = new Vector3f(effect.rotation);
         this.progress = effect.progress;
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
         if ((!hand || this.renderSide.hasRight()) && (!HeroRenderer.Pass.isTexturePass(pass) || this.texture.hasTexture(pass))) {
            float mult = this.progress;
            if (mult > 0.0F) {
               mult = FiskMath.curve(mult);
            }

            this.pushAlpha(this.opacity, true, true);
            this.pushTexture();
            renderer.bindTexture(entity, this.texture, pass);
            if (this.renderSide.hasRight()) {
               this.renderArm(model.rightArm, scale, mult, -1);
            }

            if (!hand && this.renderSide.hasLeft()) {
               this.renderArm(model.leftArm, scale, mult, 1);
            }

            this.popTexture();
            this.popAlpha();
         }
      }

      /** Era o renderParts + render(model, r, l2, ...) do original. */
      private void renderArm(ModelPart r, float scale, float mult, int mirrorX) {
         if (r.visible && !r.skipDraw) {
            EffectRenderState s = state();
            PoseStack pose = s.pose;
            pose.pushPose();
            r.translateAndRotate(pose);
            if (mult > 0.0F) {
               pose.translate(this.offset.x * mult * scale * mirrorX, this.offset.y * mult * scale, this.offset.z * mult * scale);
               pose.mulPose(Axis.ZP.rotationDegrees(mult * this.rotation.z));
               pose.mulPose(Axis.YP.rotationDegrees(mult * this.rotation.y));
               pose.mulPose(Axis.XP.rotationDegrees(mult * this.rotation.x));
               float sc = 1.0F + mult * 0.01F;
               pose.translate(2.0F * scale * mirrorX, 4.0F * scale, 0.0F);
               pose.scale(sc, sc, sc);
               pose.translate(-2.0F * scale * mirrorX, -4.0F * scale, 0.0F);
            }

            s.renderPartFlat(r);
            pose.popPose();
         }
      }
   }
}
