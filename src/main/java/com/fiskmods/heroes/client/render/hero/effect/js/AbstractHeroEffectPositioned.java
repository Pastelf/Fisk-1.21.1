package com.fiskmods.heroes.client.render.hero.effect.js;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.pack.js.hero.AnchorHolder;
import com.fiskmods.heroes.client.pack.js.hero.CubeOffset;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.pack.json.hero.SlotType;
import com.fiskmods.heroes.client.pack.json.model.AbstractTblModelRenderer;
import com.fiskmods.heroes.client.render.hero.HeroRendererJS;
import com.fiskmods.heroes.mapper.Accessor;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.function.Consumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import org.joml.Vector3f;

/**
 * Um efeito preso numa parte do corpo (anchor), com deslocamento, rotação e escala, e que pode ser espelhado na parte
 * do outro lado (mirror).
 * Port: o Point3f do javax.vecmath virou o Vector3f do JOML, e as matrizes do GL viraram a PoseStack do
 * EffectRenderState. O postRender da parte é o ModelPart.translateAndRotate.
 * O deslocamento por cubo (CubeOffset do AnchorHolder) era o HolderAccess.primeAndApply/postRender: o modelo do cubo é
 * animado e a matriz segue a cadeia de cubos até ele, depois da parte do corpo.
 * STUB(port): o veneno de tutrídio (a escala do renderParts).
 */
public abstract class AbstractHeroEffectPositioned extends HeroEffectJS {
   public final AnchorHolder anchor;
   protected final Vector3f offset = new Vector3f();
   protected final Vector3f rotation = new Vector3f();
   protected final Vector3f renderScale = new Vector3f();
   protected RotationOrder rotationOrder = RotationOrder.XYZ;
   public boolean mirror;

   protected AbstractHeroEffectPositioned(BodyPart part) {
      this.anchor = new AnchorHolder(part);
   }

   public HeroEffectJS setOffset(float x, float y, float z) {
      this.offset.set(x, y, z);
      return this;
   }

   public HeroEffectJS setRotation(float x, float y, float z) {
      this.rotation.set(x, y, z);
      return this;
   }

   @Accessor.ParamNames({"order"})
   @Accessor.ParamDescs({"The order of axes. Possible values are XYZ and ZYX."})
   @Accessor.Desc("Sets the order in which axes of rotation should be applied.\nDefault: XYZ")
   public HeroEffectJS setRotationOrder(String order) {
      this.rotationOrder = RotationOrder.valueOf(order);
      return this;
   }

   public HeroEffectJS setScale(float x, float y, float z) {
      this.renderScale.set(x, y, z);
      return this;
   }

   public HeroEffectJS setScale(float scale) {
      return this.setScale(scale, scale, scale);
   }

   /**
    * Como espelhar a escala no lado de lá. Port: o original guardava a ação de GL em cada constante; aqui a conta fica
    * no Renderer, para esta classe (que os scripts veem, também no servidor dos GameTests) não tocar na PoseStack.
    */
   public enum MirrorScalingMode {
      NONE,
      SCALED,
      ROTATED
   }

   protected abstract static class Renderer extends HeroEffectRenderer {
      /** SHRenderHelper.applyScale: uma escala toda zero quer dizer "sem escala". */
      static void applyScale(PoseStack pose, Vector3f scale) {
         if (scale.x != 0.0F || scale.y != 0.0F || scale.z != 0.0F) {
            pose.scale(scale.x, scale.y, scale.z);
         }
      }

      static void applyMirror(PoseStack pose, MirrorScalingMode mode, Vector3f scale) {
         switch (mode) {
            case NONE -> applyScale(pose, scale);
            case SCALED -> pose.scale(-scale.x, scale.y, scale.z);
            case ROTATED -> {
               pose.mulPose(Axis.YP.rotationDegrees(180.0F));
               applyScale(pose, scale);
            }
         }
      }

      static void applyRotation(PoseStack pose, RotationOrder order, Vector3f p, float x, float y, float z) {
         if (order == RotationOrder.XYZ) {
            rotate(pose, Axis.XP, p.x * x);
            rotate(pose, Axis.YP, p.y * y);
            rotate(pose, Axis.ZP, p.z * z);
         } else {
            rotate(pose, Axis.ZP, p.z * z);
            rotate(pose, Axis.YP, p.y * y);
            rotate(pose, Axis.XP, p.x * x);
         }
      }

      private static void rotate(PoseStack pose, Axis axis, float degrees) {
         if (degrees != 0.0F) {
            pose.mulPose(axis.rotationDegrees(degrees));
         }
      }

      private final AnchorHolder anchor;
      private final Vector3f offset;
      private final Vector3f rotation;
      private final Vector3f renderScale;
      private final RotationOrder rotationOrder;
      private final boolean mirror;

      public Renderer(AbstractHeroEffectPositioned effect) {
         this.anchor = new AnchorHolder(effect.anchor);
         this.offset = new Vector3f(effect.offset);
         this.rotation = new Vector3f(effect.rotation);
         this.renderScale = new Vector3f(effect.renderScale);
         this.rotationOrder = effect.rotationOrder;
         this.mirror = effect.mirror;
      }

      protected abstract boolean canRenderPass(int pass);

      protected abstract void render(HeroRendererJS renderer, ModelBipedMultiLayer model, Entity entity, int pass, float scale, boolean hand);

      protected MirrorScalingMode getMirrorMode() {
         return MirrorScalingMode.ROTATED;
      }

      /**
       * Era o model.renderParts(entity, anchor, opposite, ...): só desenha se a parte estiver à mostra nesta peça, e
       * entrega o "postRender" da parte (levar a matriz até ela).
       */
      private void renderAnchored(ModelBipedMultiLayer model, Entity entity, boolean opposite, Consumer<Runnable> render) {
         renderAnchored(this.anchor, model, entity, opposite, render);
      }

      /** Port: estático para os outros efeitos com âncora (opening_mask, ears, antennae, wings) usarem o mesmo caminho. */
      static void renderAnchored(AnchorHolder anchor, ModelBipedMultiLayer model, Entity entity, boolean opposite, Consumer<Runnable> render) {
         PoseStack pose = state().pose;
         CubeOffset cubeOffset = anchor.getOffset();
         if (cubeOffset != null) {
            cubeOffset.primeAndApply(entity);
         }

         if (anchor.shouldIgnoreAnchor()) {
            render.accept(() -> {});
         } else {
            BodyPart part = opposite ? anchor.getPart().opposite() : anchor.getPart();
            ModelPart r = part.getPart(model);
            if (r.visible && !r.skipDraw) {
               render.accept(() -> r.translateAndRotate(pose));
            }
         }
      }

      private void postRenderOffset(PoseStack pose, boolean isMirrored, float scale) {
         postRenderOffset(this.anchor, pose, isMirrored, scale);
      }

      /**
       * O CubeOffset.postRender do original (HolderAccess.postRender): leva a matriz até o cubo (no lado espelhado, até o
       * cubo do outro nome).
       */
      static void postRenderOffset(AnchorHolder anchor, PoseStack pose, boolean isMirrored, float scale) {
         CubeOffset cubeOffset = anchor.getOffset();
         AbstractTblModelRenderer r = cubeOffset != null ? cubeOffset.getCube(isMirrored) : null;
         if (r != null) {
            if (!isMirrored || !anchor.hasMirror()) {
               postRenderCube(pose, r, 1, scale);
            } else if (cubeOffset.shouldGenerateMirror()) {
               postRenderCube(pose, r, -1, scale);
            } else {
               pose.mulPose(Axis.YP.rotationDegrees(180.0F));
               postRenderCube(pose, r, 1, scale);
               pose.mulPose(Axis.YP.rotationDegrees(-180.0F));
            }
         }
      }

      private static void postRenderCube(PoseStack pose, AbstractTblModelRenderer r, int m, float scale) {
         if (!r.isHidden && r.showModel) {
            if (r.parent != null) {
               postRenderCube(pose, r.parent, m, scale);
            }

            if (r.rotationPointX != 0.0F || r.rotationPointY != 0.0F || r.rotationPointZ != 0.0F) {
               pose.translate(m * r.rotationPointX * scale, r.rotationPointY * scale, r.rotationPointZ * scale);
            }

            rotate(pose, Axis.ZP, m * r.rotateAngleZ * Mth.RAD_TO_DEG);
            rotate(pose, Axis.YP, m * r.rotateAngleY * Mth.RAD_TO_DEG);
            rotate(pose, Axis.XP, r.rotateAngleX * Mth.RAD_TO_DEG);
         }
      }

      private void place(boolean mirrored, float scale) {
         PoseStack pose = state().pose;
         this.postRenderOffset(pose, mirrored, scale);
         if (mirrored) {
            pose.translate(this.offset.x * scale, this.offset.y * scale, this.offset.z * scale);
            applyRotation(pose, this.rotationOrder, this.rotation, 1.0F, -1.0F, -1.0F);
            applyMirror(pose, this.getMirrorMode(), this.renderScale);
         } else {
            pose.translate(-this.offset.x * scale, this.offset.y * scale, this.offset.z * scale);
            applyRotation(pose, this.rotationOrder, this.rotation, 1.0F, 1.0F, 1.0F);
            applyScale(pose, this.renderScale);
         }
      }

      protected final void renderAll(ModelBipedMultiLayer model, Entity entity, int pass, float scale, boolean hand, Consumer<Boolean> render) {
         PoseStack pose = state().pose;
         if (!hand && this.mirror && !this.anchor.hasMirror()) {
            this.renderAnchored(model, entity, false, postRender -> {
               pose.pushPose();
               postRender.run();
               for (boolean mirrored : new boolean[]{false, true}) {
                  pose.pushPose();
                  this.place(mirrored, scale);
                  render.accept(mirrored);
                  pose.popPose();
               }

               pose.popPose();
            });
         } else {
            if (!hand || this.anchor.is(BodyPart.RIGHT_ARM)) {
               this.renderAnchored(model, entity, false, postRender -> {
                  pose.pushPose();
                  postRender.run();
                  this.place(false, scale);
                  render.accept(false);
                  pose.popPose();
               });
            }

            if (this.mirror && this.anchor.hasMirror() && (!hand || this.anchor.is(BodyPart.LEFT_ARM))) {
               this.renderAnchored(model, entity, true, postRender -> {
                  pose.pushPose();
                  postRender.run();
                  this.place(true, scale);
                  render.accept(true);
                  pose.popPose();
               });
            }
         }
      }

      @Override
      public final void render(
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
         if (this.canRenderPass(pass) && (!hand || this.anchor.is(BodyPart.RIGHT_ARM) || this.mirror && this.anchor.is(BodyPart.LEFT_ARM))) {
            this.render(renderer, model, entity, pass, scale, hand);
         }
      }

      @Override
      protected boolean shouldIgnoreAnchorFP() {
         return this.anchor.shouldIgnoreAnchor();
      }
   }

   /** A ordem dos eixos da rotação. Port: a conta (o apply do original) fica no Renderer.applyRotation. */
   public enum RotationOrder {
      XYZ,
      ZYX
   }
}
