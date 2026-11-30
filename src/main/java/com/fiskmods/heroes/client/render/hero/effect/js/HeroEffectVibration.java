package com.fiskmods.heroes.client.render.hero.effect.js;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.render.hero.HeroRendererJS;
import java.util.List;
import net.minecraft.world.entity.Entity;

/** O corpo vibrando (Zoom, Reverse-Flash): várias cópias meio transparentes da peça, balançando em volta. */
public class HeroEffectVibration extends AbstractHeroEffectOverlay {
   @Override
   protected HeroEffectVibration.Renderer createRenderer(List<HeroEffectRenderer> wrapped, boolean last) {
      return new HeroEffectVibration.Renderer(wrapped, last);
   }

   private static class Renderer extends AbstractHeroEffectOverlay.Renderer {
      public Renderer(List<HeroEffectRenderer> wrapped, boolean last) {
         super(wrapped, last);
      }

      @Override
      protected void renderInternal(HeroRendererJS renderer, ModelBipedMultiLayer model, Entity entity, int pass, Runnable runnable) {
         if (renderer.isPassTextured(pass)) {
            int q = 2;
            int layers = 10 * q;
            float smear = 0.03F / q;
            float spread = 0.075F;
            float a = 1.0F / layers;
            float t = 18.0F;
            float ticks = entity.tickCount + FiskHeroes.proxy.getRenderTick();
            if (pass == GLOW) {
               smear /= 2.0F;
               layers *= 3;
               a = (float)(a * 1.2);
            }

            EffectRenderState s = state();
            this.pushTexture();
            renderer.bindDefaultTexture(pass);
            s.depthMask = false;
            s.alpha = a;

            for (int i = 0; i < layers; i++) {
               double d = Math.sin((ticks - i * smear) * t) * spread;
               double d1 = Math.cos((ticks - i * smear) * t * 2.0F) * spread;
               s.pose.pushPose();
               s.pose.translate(pass == GLOW ? d * 1.5 : d, 0.0, -d1 / 2.0);
               runnable.run();
               s.pose.popPose();
            }

            s.alpha = 1.0F;
            s.depthMask = true;
            this.popTexture();
         }
      }
   }
}
