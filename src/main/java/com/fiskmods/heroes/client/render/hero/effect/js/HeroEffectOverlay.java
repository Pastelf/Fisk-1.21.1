package com.fiskmods.heroes.client.render.hero.effect.js;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.pack.json.hero.MultiTexture;
import com.fiskmods.heroes.client.pack.json.hero.SlotType;
import com.fiskmods.heroes.client.render.hero.HeroRendererJS;
import net.minecraft.world.entity.Entity;

/** Redesenha as partes da peça com outra textura (visor, olhos, luzes que acendem...). */
public class HeroEffectOverlay extends HeroEffectJS {
   public final MultiTexture texture = MultiTexture.undefined();
   public float opacity = 1.0F;

   @Override
   public void render() {
      if (this.opacity > 0.0F) {
         super.render();
      }
   }

   @Override
   protected HeroEffectRenderer createRenderer() {
      return new HeroEffectOverlay.Renderer(this);
   }

   private static class Renderer extends HeroEffectRenderer {
      public final MultiTexture texture;
      public final float opacity;

      public Renderer(HeroEffectOverlay effect) {
         this.texture = MultiTexture.copy(effect.texture);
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
         if (this.texture.hasTexture(pass)) {
            this.pushAlpha(this.opacity, false);
            this.pushTexture();
            renderer.bindTexture(entity, this.texture, pass);
            runnable.run();
            this.popTexture();
            this.popAlpha();
         }
      }
   }
}
