package com.fiskmods.heroes.client.render.effect;

import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.client.render.hero.property.RenderPropForcefield;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;

/**
 * O campo de força (RenderPropForcefield), preso ao herói enquanto alguma propriedade dele quer desenhar.
 * Port: no 1.7.10 a posição do jogador no cliente era a dos olhos; aqui a origem é os pés, então sobe a altura dos
 * olhos em pé (o original não descia ao agachar). O 0,21 de folga é o mesmo nas duas câmeras.
 */
public enum EffectForcefield implements Effect {
   INSTANCE;

   @Override
   public void doRender(Effect.Entry e, PoseStack pose, MultiBufferSource buffers, LivingEntity anchor, boolean isClientPlayer, boolean isFirstPerson, float partialTicks) {
      HeroIteration iter = HeroTracker.iter(anchor);
      if (iter != null) {
         HeroRenderer renderer = HeroRenderer.get(iter, anchor);
         List<RenderPropForcefield> list = renderer.getProps(RenderPropForcefield.class, (Predicate<RenderPropForcefield>)(t -> t.shouldRender(anchor)));
         if (!list.isEmpty()) {
            float scale = anchor.getBbHeight() / 1.8F;
            pose.pushPose();
            pose.translate(0.0F, anchor.getEyeHeight(Pose.STANDING) - 0.21F * scale, 0.0F);
            pose.scale(scale, -scale, -scale);
            pose.mulPose(Axis.YP.rotationDegrees(Mth.lerp(partialTicks, anchor.yBodyRotO, anchor.yBodyRot)));
            if (isFirstPerson) {
               pose.scale(-1.0F, 1.0F, 1.0F);
            }

            for (RenderPropForcefield prop : list) {
               RenderPropForcefield.Renderer.renderForcefield(prop, pose, buffers, anchor, 0.0625F, partialTicks);
            }

            pose.popPose();
         }
      }
   }

   @Override
   public void onUpdate(Effect.Entry e, LivingEntity anchor) {
      HeroIteration iter = HeroTracker.iter(anchor);
      HeroRenderer renderer;
      if (iter == null
         || (renderer = HeroRenderer.get(iter, anchor)) == null
         || renderer.getPropStream(RenderPropForcefield.class, t -> t.shouldRender(anchor)).findAny().isEmpty()) {
         e.markForDeletion();
      }
   }
}
