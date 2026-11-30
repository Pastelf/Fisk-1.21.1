package com.fiskmods.heroes.client.render.hero.effect.js;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.SHResourceHandler;
import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.pack.js.hero.BeamRendererHolder;
import com.fiskmods.heroes.client.pack.js.hero.CachedColor;
import com.fiskmods.heroes.client.pack.js.hero.HolderAccess;
import com.fiskmods.heroes.client.pack.js.hero.ShapeHolder;
import com.fiskmods.heroes.client.pack.json.beam.BeamAspect;
import com.fiskmods.heroes.client.pack.json.beam.JsonBeam;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.pack.json.shape.JsonShape;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.client.render.hero.HeroRendererJS;
import com.fiskmods.heroes.mapper.Accessor;
import com.fiskmods.heroes.util.function.QuadConsumer;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector2f;

/**
 * Linhas desenhadas com um feixe (laser, raio, linha) ao longo de uma forma: as mandalas do Doutor Estranho, os
 * glifos do Mystério, as linhas de luz do Átomo, a espada mística...
 */
public class HeroEffectLines extends AbstractHeroEffectPositioned {
   ShapeHolder shapeHolder;
   BeamRendererHolder rendererHolder;
   public final CachedColor color = new CachedColor();
   public float progress = 1.0F;
   public float opacity = 1.0F;

   public HeroEffectLines() {
      super(BodyPart.RIGHT_ARM);
   }

   @Accessor.ParamNames({"shape"})
   @Accessor.ParamDescs({"The shape resource object"})
   @Accessor.Desc("Sets the shape to use when rendering the lines.")
   public HeroEffectJS setShape(ShapeHolder obj) {
      this.shapeHolder = obj;
      return this;
   }

   @Accessor.ParamNames({"beamRenderer"})
   @Accessor.ParamDescs({"The beam renderer resource object"})
   @Accessor.Desc("Sets the beam renderer to use when rendering the lines.")
   public HeroEffectJS setRenderer(BeamRendererHolder obj) {
      this.rendererHolder = obj;
      return this;
   }

   @Override
   public void render() {
      if (this.opacity > 0.0F
         && this.progress > 0.0F
         && this.shapeHolder != null
         && (HolderAccess.get(this.shapeHolder) != null || !HolderAccess.getLines(this.shapeHolder).isEmpty())) {
         super.render();
      }
   }

   @Override
   protected boolean shouldRenderLast() {
      return true;
   }

   @Override
   protected HeroEffectRenderer createRenderer() {
      return new HeroEffectLines.Renderer(this);
   }

   private static class Renderer extends AbstractHeroEffectPositioned.Renderer {
      private final ShapeHolder shapeHolder;
      private final BeamRendererHolder rendererHolder;
      private final CachedColor color;
      private final float progress;
      private final float opacity;

      public Renderer(HeroEffectLines effect) {
         super(effect);
         this.shapeHolder = new ShapeHolder(effect.shapeHolder);
         this.rendererHolder = effect.rendererHolder;
         this.color = new CachedColor(effect.color);
         this.progress = effect.progress;
         this.opacity = effect.opacity;
      }

      @Override
      protected AbstractHeroEffectPositioned.MirrorScalingMode getMirrorMode() {
         return AbstractHeroEffectPositioned.MirrorScalingMode.SCALED;
      }

      @Override
      protected boolean canRenderPass(int pass) {
         return pass == HeroRenderer.Pass.GLOW;
      }

      private void render(Entity entity, float time, float scale, boolean isClientPlayer, boolean isFirstPerson, float partialTicks) {
         EffectRenderState s = state();
         JsonShape shape = HolderAccess.get(this.shapeHolder);
         List<ShapeHolder.Line> lines = HolderAccess.getLines(this.shapeHolder);
         JsonBeam type;
         if (this.rendererHolder == null || (type = HolderAccess.get(this.rendererHolder)) == null) {
            type = SHResourceHandler.getHeatVisionBeam();
         }

         for (BeamAspect aspect : type.aspects) {
            QuadConsumer<Vec3, Vec3, Vector2f, Long> func = (srcx, dstx, size, seed) -> aspect.renderer
                  .render(
                     s.pose,
                     s.buffers,
                     entity,
                     size,
                     aspect.scale,
                     seed,
                     srcx,
                     dstx,
                     this.color.toVector(),
                     this.opacity * aspect.opacityStart,
                     this.opacity * aspect.opacityEnd,
                     1.0F,
                     1.0F,
                     time,
                     scale / 16.0F,
                     isClientPlayer,
                     isFirstPerson,
                     partialTicks
                  );
            aspect.renderer.preRender(s.pose, true);
            if (shape != null) {
               shape.dataFormat.format.renderLines(shape, entity, scale, this.progress, time, func);
            }

            for (ShapeHolder.Line line : lines) {
               Vec3 src = new Vec3((double)(line.start.x * scale), (double)(line.start.y * scale), (double)(line.start.z * scale));
               Vec3 dst = new Vec3((double)(line.end.x * scale), (double)(line.end.y * scale), (double)(line.end.z * scale));
               if (this.progress > 0.0F) {
                  dst = src.lerp(dst, (double)this.progress); // era o Vectors.interpolate(dst, src, progress)
               }

               func.accept(src, dst, line.size, line.seed);
            }

            aspect.renderer.postRender(s.pose, true);
         }
      }

      /**
       * Port: o cull que o original ligava (GL_CULL_FACE) já vem nos RenderTypes dos feixes, e a cor do GL que ele
       * devolvia no fim não é mexida (cada vértice leva a cor dele). Sem o jogo aberto (testes), o tempo é o tick 0.
       */
      @Override
      protected void render(HeroRendererJS renderer, ModelBipedMultiLayer model, Entity entity, int pass, float scale, boolean hand) {
         Minecraft mc = Minecraft.getInstance();
         boolean isClientPlayer = entity != null && FiskHeroes.proxy.isClientPlayer(entity);
         boolean isFirstPerson = isClientPlayer && mc.options.getCameraType().isFirstPerson();
         float partialTicks = mc != null ? FiskHeroes.proxy.getRenderTick() : 0.0F;
         float time = (entity != null ? entity.tickCount : 0) + partialTicks;
         this.pushTexture();
         super.renderAll(model, entity, pass, scale, hand, mirrored -> this.render(entity, time, scale, isClientPlayer, isFirstPerson, partialTicks));
         this.popTexture();
      }
   }
}
