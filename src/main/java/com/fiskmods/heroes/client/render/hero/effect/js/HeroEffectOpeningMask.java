package com.fiskmods.heroes.client.render.hero.effect.js;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.pack.js.hero.AnchorHolder;
import com.fiskmods.heroes.client.pack.js.hero.CubeOffset;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.pack.json.hero.MultiTexture;
import com.fiskmods.heroes.client.pack.json.hero.SlotType;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.client.render.hero.HeroRendererJS;
import com.fiskmods.heroes.mapper.Accessor;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.Entity;
import org.joml.Vector3f;

/**
 * A máscara que se abre: desenha de novo a parte do corpo (a cabeça, por padrão) com a textura do efeito, deslocada e
 * girada conforme o progresso.
 * Port: o Point3f virou o Vector3f do JOML; os cubos da parte são desenhados com a pose dela zerada (como o original
 * zerava o rotateAngle/rotationPoint), já com a matriz levada até ela.
 */
public class HeroEffectOpeningMask extends HeroEffectJS {
   public final MultiTexture texture = MultiTexture.undefined();
   public final AnchorHolder anchor = new AnchorHolder(BodyPart.HEAD);
   private final Vector3f offset = new Vector3f();
   private final Vector3f rotation = new Vector3f();
   @Accessor.Desc("How far open this mask is. More specifically, as 'progress' approaches 1.0, the offset and rotation of the effect approaches those set by the setOffset() and setRotation() functions.")
   public float progress = 1.0F;
   public float opacity = 1.0F;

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
      return new HeroEffectOpeningMask.Renderer(this);
   }

   private static class Renderer extends HeroEffectRenderer {
      private final MultiTexture texture;
      private final AnchorHolder anchor;
      private final Vector3f offset;
      private final Vector3f rotation;
      private final float progress;
      private final float opacity;

      public Renderer(HeroEffectOpeningMask effect) {
         this.texture = MultiTexture.copy(effect.texture);
         this.anchor = new AnchorHolder(effect.anchor);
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
         if ((!hand || this.anchor.is(BodyPart.RIGHT_ARM)) && (!HeroRenderer.Pass.isTexturePass(pass) || this.texture.hasTexture(pass))) {
            BodyPart part = this.anchor.getPart();
            ModelPart r = part.getPart(model);
            if (r.visible && !r.skipDraw) {
               EffectRenderState s = state();
               PoseStack pose = s.pose;
               ModelPart l2 = part.getPartL2(model);
               float y = 1.0F - (float)Math.cos(this.progress * Math.PI / 2.0);
               float x = (float)Math.sin(this.progress * Math.PI / 2.0);
               float sc = 1.0F + 0.002F * this.progress;
               this.pushAlpha(this.opacity, true, true);
               this.pushTexture();
               renderer.bindTexture(entity, this.texture, pass);
               CubeOffset cubeOffset = this.anchor.getOffset();
               if (cubeOffset != null) {
                  cubeOffset.primeAndApply(entity);
               }

               pose.pushPose();
               r.translateAndRotate(pose);
               AbstractHeroEffectPositioned.Renderer.postRenderOffset(this.anchor, pose, false, scale);
               pose.translate(x * this.offset.x * scale, y * this.offset.y * scale, x * this.offset.z * scale);
               pose.mulPose(Axis.ZP.rotationDegrees(this.progress * this.rotation.z));
               pose.mulPose(Axis.YP.rotationDegrees(this.progress * this.rotation.y));
               pose.mulPose(Axis.XP.rotationDegrees(this.progress * this.rotation.x));
               pose.scale(sc, sc, sc);
               s.renderPartFlat(r);
               // Port: a L2 das outras partes é filha da parte e já foi junto; o chapéu (a L2 da cabeça) não é.
               if (l2 != null && l2 == model.hat) {
                  s.renderPartFlat(l2);
               }

               pose.popPose();
               this.popTexture();
               this.popAlpha();
            }
         }
      }

      @Override
      protected boolean shouldIgnoreAnchorFP() {
         return this.anchor.shouldIgnoreAnchor();
      }
   }
}
