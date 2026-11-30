package com.fiskmods.heroes.client.render.hero.effect.js;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.pack.js.hero.CachedColor;
import com.fiskmods.heroes.client.pack.json.hero.MultiTexture;
import com.fiskmods.heroes.client.render.hero.HeroRendererJS;
import java.util.List;
import net.minecraft.world.entity.Entity;

/** O metal em brasa (Homem de Ferro, Colossus, Cidadão de Aço): uma textura somada por cima da peça, na cor do calor. */
public class HeroEffectMetalHeat extends AbstractHeroEffectOverlay {
   public final MultiTexture texture = MultiTexture.empty();
   public final CachedColor color = new CachedColor().set(0xFFBF7F);
   public float opacity = 1.0F;

   @Override
   public void render() {
      if (this.opacity > 0.0F) {
         super.render();
      }
   }

   @Override
   protected HeroEffectMetalHeat.Renderer createRenderer(List<HeroEffectRenderer> wrapped, boolean last) {
      return new HeroEffectMetalHeat.Renderer(wrapped, last, this.texture, this.color, this.opacity);
   }

   private static class Renderer extends AbstractHeroEffectOverlay.Renderer {
      private final MultiTexture texture;
      private final CachedColor color;
      private final float opacity;

      public Renderer(List<HeroEffectRenderer> wrapped, boolean last, MultiTexture texture, CachedColor color, float opacity) {
         super(wrapped, last);
         this.texture = MultiTexture.copy(texture);
         this.color = new CachedColor(color);
         this.opacity = opacity;
      }

      /** Port: glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_CONSTANT_ALPHA) com a constante 0 do GL dá a mistura aditiva. */
      @Override
      protected void renderInternal(HeroRendererJS renderer, ModelBipedMultiLayer model, Entity entity, int pass, Runnable runnable) {
         if (pass == GLOW) {
            EffectRenderState s = state();
            renderer.bindTexture(entity, this.texture, BASE);
            s.depthMask = false;
            s.depthEqual = true;
            s.additive = true;
            s.setColor(this.color.getHex(), this.opacity);
            runnable.run();
            s.setColor(1.0F, 1.0F, 1.0F, 1.0F);
            s.additive = false;
            s.depthEqual = false;
            s.depthMask = true;
         }
      }
   }
}
