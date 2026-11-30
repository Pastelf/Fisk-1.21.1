package com.fiskmods.heroes.client.render.hero.effect.js;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.pack.js.hero.CachedColor;
import com.fiskmods.heroes.client.pack.json.hero.SlotType;
import com.fiskmods.heroes.client.render.hero.HeroRendererJS;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.world.entity.Entity;

/** Um brilho de uma cor só por cima da peça e da pele do jogador embaixo dela (Harbinger). */
public class HeroEffectGlowerlay extends AbstractHeroEffectOverlay {
   public CachedColor color = new CachedColor();
   public float opacity = 1.0F;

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
   protected HeroEffectGlowerlay.Renderer createRenderer(List<HeroEffectRenderer> wrapped, boolean last) {
      return new HeroEffectGlowerlay.Renderer(wrapped, last, this.color, this.opacity);
   }

   private static class Renderer extends AbstractHeroEffectOverlay.Renderer {
      private final CachedColor color;
      private final float opacity;

      public Renderer(List<HeroEffectRenderer> wrapped, boolean last, CachedColor color, float opacity) {
         super(wrapped, last);
         this.color = new CachedColor(color);
         this.opacity = opacity;
      }

      @Override
      protected void renderInternal(HeroRendererJS renderer, ModelBipedMultiLayer model, Entity entity, int pass, Runnable runnable) {
         if (pass == GLOW) {
            EffectRenderState s = state();
            renderer.bindDefaultTexture(BASE);
            s.depthMask = false;
            s.depthEqual = true;
            s.textured = false;
            s.setColor(this.color.getHex(), this.opacity);
            runnable.run();
            s.setColor(1.0F, 1.0F, 1.0F, 1.0F);
            s.textured = true;
            s.depthEqual = false;
            s.depthMask = true;
         }
      }

      /**
       * Também cobre o modelo do jogador (a pele), nas partes da peça.
       * Port: as camadas de fora da skin da 1.8+ (jaqueta, mangas, calça) ficam de fora, como no modelo do 1.7.10;
       * o chapéu segue o HEADWEAR da peça.
       */
      @Override
      protected void renderPart(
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
         super.renderPart(renderer, model, entity, pass, f, f1, f2, f3, f4, scale, hand, slot, runnable);
         if (!hand && Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(entity) instanceof EntityRenderer<?> r && r instanceof PlayerRenderer render) {
            PlayerModel<?> biped = render.getModel();
            ModelPart[] outer = {biped.jacket, biped.leftSleeve, biped.rightSleeve, biped.leftPants, biped.rightPants};
            boolean[] visible = new boolean[outer.length];
            for (int i = 0; i < outer.length; i++) {
               visible[i] = outer[i].visible;
               outer[i].visible = false;
            }

            renderer.setupRenderLayers(biped, slot.ordinal());
            state().renderModel(biped);
            biped.setAllVisible(true);
            for (int i = 0; i < outer.length; i++) {
               outer[i].visible = visible[i];
            }
         }
         // STUB(port): na mão em 1ª pessoa (hand), o braço do jogador entra com o braço em 1ª pessoa
      }
   }
}
