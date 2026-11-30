package com.fiskmods.heroes.client.render.hero.effect.js;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.pack.json.hero.SlotType;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.client.render.hero.HeroRendererJS;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

/**
 * O desenho de um efeito, com os valores que ele tinha quando o script chamou render().
 * Port: os push/pop de textura, cull e alfa guardam e devolvem o EffectRenderState, no lugar do estado do GL.
 */
public abstract class HeroEffectRenderer implements HeroRenderer.Pass {
   private ResourceLocation prevTexture;
   private boolean pushedTexture;
   private boolean prevCullFace;
   private Float prevAlpha;

   public abstract void render(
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
   );

   protected boolean shouldIgnoreAnchorFP() {
      return false;
   }

   protected static EffectRenderState state() {
      return EffectRenderState.current;
   }

   protected void pushTexture() {
      this.prevTexture = state().texture;
      this.pushedTexture = true;
   }

   protected void popTexture() {
      if (this.pushedTexture) {
         state().texture = this.prevTexture;
         this.pushedTexture = false;
      }
   }

   protected void pushCull(boolean enable) {
      this.prevCullFace = state().cull;
      state().cull = enable;
   }

   protected void popCull() {
      state().cull = this.prevCullFace;
   }

   protected void pushAlpha(float opacity, boolean preserve, boolean multiply) {
      if (opacity < 1.0F) {
         EffectRenderState s = state();
         if (preserve) {
            this.prevAlpha = s.alpha;
            if (multiply) {
               opacity *= this.prevAlpha;
            }

            s.alpha = opacity;
         } else {
            this.prevAlpha = 1.0F;
            s.setColor(1.0F, 1.0F, 1.0F, opacity);
         }

         if (opacity < 0.6F) {
            s.depthMask = false;
         }
      }
   }

   protected void pushAlpha(float opacity, boolean preserve) {
      this.pushAlpha(opacity, preserve, false);
   }

   protected void popAlpha() {
      if (this.prevAlpha != null) {
         state().alpha = this.prevAlpha;
         state().depthMask = true;
         this.prevAlpha = null;
      }
   }
}
