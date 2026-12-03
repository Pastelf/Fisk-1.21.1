package com.fiskmods.heroes.client.render.hero.effect.js;

import com.fiskmods.heroes.client.DefaultWingAnimation;
import com.fiskmods.heroes.client.WingPair;
import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.model.ModelFalconWings;
import com.fiskmods.heroes.client.pack.js.hero.AnchorHolder;
import com.fiskmods.heroes.client.pack.js.hero.HolderAccess;
import com.fiskmods.heroes.client.pack.js.hero.WingAnimationHolder;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.pack.json.hero.MultiTexture;
import com.fiskmods.heroes.client.pack.json.hero.SlotType;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.client.render.hero.HeroRendererJS;
import com.fiskmods.heroes.mapper.Accessor;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraft.world.entity.Entity;

/** As asas mecânicas do Falcão (e do Capitão América Sam): abrem no voo e viram escudo no braço direito. */
public class HeroEffectWings extends HeroEffectJS {
   private WingAnimationHolder animation;
   public final MultiTexture texture = MultiTexture.undefined();
   public final AnchorHolder anchor = new AnchorHolder(BodyPart.BODY);
   @Accessor.Desc("How unfolded these wings are.")
   public float unfold = 1.0F;
   @Accessor.Desc("How unfolded the right wing is when used as a shield.")
   public float shieldUnfold;
   public float opacity = 1.0F;
   private float yOffset;

   @Accessor.ParamNames({"yOffset"})
   @Accessor.Desc("Sets how far down the rotation point of each wing is, in pixels.\n\nCan only be invoked during the init() phase.")
   public HeroEffectJS setYOffset(float yOffset) {
      this.assertInit("setYOffset");
      this.yOffset = yOffset;
      return this;
   }

   @Accessor.ParamNames({"key"})
   @Accessor.ParamDescs({"The namespaced path key corresponding to the animation file to be bound"})
   @Accessor.Desc("Constructs and binds a new wing animation to this effect.\n\nCan only be invoked during the init() phase.")
   public WingAnimationHolder bindAnimation(String key) {
      this.assertInit("bindAnimation");
      return this.animation = new WingAnimationHolder(key);
   }

   @Override
   public void render() {
      if (this.opacity > 0.0F) {
         super.render();
      }
   }

   /** Port: o ModelFalconWings era criado aqui; agora o Renderer (só do cliente) cria o modelo de cada yOffset. */
   @Override
   protected void load(ResourceProvider manager) throws IOException {
      if (this.animation != null) {
         HolderAccess.load(this.animation, manager);
      }
   }

   @Override
   protected boolean shouldRenderLast() {
      return this.opacity < 1.0F;
   }

   @Override
   protected HeroEffectRenderer createRenderer() {
      return new HeroEffectWings.Renderer(this);
   }

   private static class Renderer extends HeroEffectRenderer {
      /** Os modelos por yOffset; o setAngles os reposiciona a cada desenho, então podem ser divididos. */
      private static final Map<Float, ModelFalconWings> MODELS = new HashMap<>();
      private final ModelFalconWings modelWings;
      private final WingAnimationHolder animation;
      private final MultiTexture texture;
      private final AnchorHolder anchor;
      private final float unfold;
      private final float shieldUnfold;
      private final float opacity;

      public Renderer(HeroEffectWings effect) {
         this.modelWings = MODELS.computeIfAbsent(effect.yOffset, ModelFalconWings::new);
         this.animation = effect.animation;
         this.texture = MultiTexture.copy(effect.texture);
         this.anchor = new AnchorHolder(effect.anchor);
         this.unfold = effect.unfold;
         this.shieldUnfold = effect.shieldUnfold;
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
         if (!HeroRenderer.Pass.isTexturePass(pass) || this.texture.hasTexture(pass)) {
            if (!hand || this.anchor.is(BodyPart.RIGHT_ARM)) {
               this.pushAlpha(this.opacity, true, true);
               this.renderNormal(renderer, model, entity, pass, scale);
               this.popAlpha();
            }
            // STUB(port): em 1ª pessoa, com a âncora no corpo, a asa direita aparece presa no braço (renderFirstPerson),
            // junto com os outros efeitos no braço em 1ª pessoa (postRenderArm).
         }
      }

      private void renderNormal(HeroRendererJS renderer, ModelBipedMultiLayer model, Entity entity, int pass, float scale) {
         AbstractHeroEffectPositioned.Renderer.renderAnchored(this.anchor, model, entity, false, postRender -> {
            EffectRenderState s = state();
            PoseStack pose = s.pose;
            float sc = 1.0F + this.unfold * 0.5F;
            WingPair pair = new WingPair();
            // Port: sem entidade, as asas ficam na pose de repouso (o prime do original quebrava).
            if (entity != null) {
               if (this.animation != null && HolderAccess.get(this.animation) != null) {
                  HolderAccess.primeAndApply(this.animation, entity, pair);
               } else {
                  DefaultWingAnimation.apply(entity, pair, this.unfold);
               }
            }

            this.pushTexture();
            renderer.bindTexture(entity, this.texture, pass);
            this.modelWings.setAngles(entity, pair, this.unfold, this.shieldUnfold);
            if (s.alpha > 0.0F) {
               VertexConsumer buffer = s.buffers.getBuffer(s.renderType());
               pose.pushPose();
               postRender.run();
               AbstractHeroEffectPositioned.Renderer.postRenderOffset(this.anchor, pose, false, scale);
               this.modelWings.render(1, sc, scale, pose, buffer, s.packedLight(), s.overlay, s.color());
               this.modelWings.render(0, Math.max(sc, 1.0F + this.shieldUnfold * 0.5F), scale, pose, buffer, s.packedLight(), s.overlay, s.color());
               pose.popPose();
            }

            this.popTexture();
         });
      }

      @Override
      protected boolean shouldIgnoreAnchorFP() {
         return this.anchor.shouldIgnoreAnchor();
      }
   }
}
