package com.fiskmods.heroes.client.render.hero.effect.js;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.model.shape.ShapeRenderer;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.pack.json.hero.SlotType;
import com.fiskmods.heroes.client.render.hero.HeroRendererJS;
import com.fiskmods.heroes.mapper.Accessor;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraft.world.entity.Entity;

/**
 * O peito saliente (das heroínas): uma faixa da textura do corpo dobrada para fora do peito, com a textura da própria
 * peça (a camada de base e a segunda camada, um pouco maior).
 */
public class HeroEffectChest extends HeroEffectJS {
   private BodyPart anchor = BodyPart.BODY;
   float extrude = 1.0F;
   float yOffset = 1.0F;
   public float opacity = 1.0F;
   /** Port: no original eram as formas montadas no load(); aqui só marca que há o que desenhar (ver o Renderer). */
   private boolean loaded;

   @Accessor.ParamNames({"bodyPart"})
   @Accessor.ParamDescs({"The body part"})
   @Accessor.Desc("Sets this effect to be anchored to the given body part.")
   public HeroEffectJS setAnchor(String s) {
      this.anchor = BodyPart.getOrDefault(s, BodyPart.BODY);
      return this;
   }

   @Accessor.ParamNames({"extrude"})
   @Accessor.ParamDescs({"Amount to extrude by"})
   @Accessor.Desc("Sets the distance that this effect will protrude from the chest, in pixels.\n\nCan only be invoked during the init() phase.")
   public HeroEffectJS setExtrude(float extrude) {
      this.assertInit("setExtrude");
      this.extrude = extrude;
      return this;
   }

   @Accessor.ParamNames({"yOffset"})
   @Accessor.Desc("Sets how far down from the base of the neck that this effect should render. Given in pixels.\n\nCan only be invoked during the init() phase.")
   public HeroEffectJS setYOffset(float yOffset) {
      this.assertInit("setYOffset");
      this.yOffset = yOffset;
      return this;
   }

   @Override
   public void render() {
      if (this.opacity > 0.0F && this.loaded) {
         super.render();
      }
   }

   @Override
   protected void load(ResourceProvider manager) throws IOException {
      this.loaded = this.extrude != 0.0F;
   }

   @Override
   protected boolean shouldRenderLast() {
      return this.opacity < 1.0F;
   }

   @Override
   protected HeroEffectRenderer createRenderer() {
      return new HeroEffectChest.Renderer(this);
   }

   private static class Renderer extends HeroEffectRenderer {
      /**
       * Port: as formas eram montadas no load() e guardadas no efeito; aqui ficam no Renderer (só do cliente), para a
       * classe que os scripts veem não carregar o ShapeRenderer no servidor, montadas na primeira vez para cada
       * extrude/yOffset. [0] é a base e [1] a segunda camada; em cada uma, [glint].
       */
      private static final Map<Long, ShapeRenderer[][]> SHAPES = new HashMap<>();
      private final BodyPart anchor;
      private final ShapeRenderer[] base;
      private final ShapeRenderer[] overlay;
      private final float opacity;

      public Renderer(HeroEffectChest effect) {
         ShapeRenderer[][] shapes = SHAPES.computeIfAbsent(
            (long)Float.floatToIntBits(effect.extrude) << 32 | Float.floatToIntBits(effect.yOffset) & 0xFFFFFFFFL,
            k -> build(effect.extrude, effect.yOffset)
         );
         this.anchor = effect.anchor;
         this.base = shapes[0];
         this.overlay = shapes[1];
         this.opacity = effect.opacity;
      }

      static ShapeRenderer[][] build(float extrude, float yOffset) {
         ShapeRenderer[] base = new ShapeRenderer[]{new ShapeRenderer(64, 64), new ShapeRenderer(64, 64)};
         ShapeRenderer[] overlay = new ShapeRenderer[]{new ShapeRenderer(64, 64), new ShapeRenderer(64, 64)};

         for (int glint = 0; glint < 2; glint++) {
            float x = 0.0F;
            float y = yOffset;
            float defTexWidth = 6.0F;
            float defTexX = 20.0F + (8.0F - defTexWidth) / 2.0F;
            float defTexY = y + (float)(glint == 1 ? 4 : 20);
            float texHeight = 2.0F;
   
            for (int layer = 0; layer < 2; layer++) {
               ShapeRenderer renderer = new ShapeRenderer[]{base[glint], overlay[glint]}[layer];
               float texY = defTexY;
               y = yOffset;
               if (layer == 1) {
                  texY = defTexY + 16.0F;
               }
   
               renderer.startBuildingQuads();
               renderer.addVertex(defTexWidth / 2.0F, y, -2.0F, defTexWidth + defTexX, texY);
               renderer.addVertex(-defTexWidth / 2.0F, y, -2.0F, defTexX, texY);
               renderer.addVertex(-defTexWidth / 2.0F, texHeight + y, -2.0F - extrude, defTexX, texHeight + texY);
               renderer.addVertex(defTexWidth / 2.0F, texHeight + y, -2.0F - extrude, defTexWidth + defTexX, texHeight + texY);
               renderer.build();
               float texWidth = 4.0F - defTexWidth / 2.0F;
               x = -(texWidth + defTexWidth) / 2.0F;
               float texX = 20.0F;
               renderer.startBuildingQuads();
               renderer.addVertex(texWidth / 2.0F + x, y, -2.0F, texWidth + texX, texY);
               renderer.addVertex(-texWidth / 2.0F + x, y, -2.0F, texX, texY);
               renderer.addVertex(-texWidth / 2.0F + x, texHeight + y, -2.0F, texX, texHeight + texY);
               renderer.addVertex(texWidth / 2.0F + x, texHeight + y, -2.0F - extrude, texWidth + texX, texHeight + texY);
               renderer.build();
               texWidth = 4.0F - defTexWidth / 2.0F;
               x = (texWidth + defTexWidth) / 2.0F;
               texX = 28.0F - (8.0F - defTexWidth) / 2.0F;
               renderer.startBuildingQuads();
               renderer.addVertex(-texWidth / 2.0F + x, y, -2.0F, texX, texY);
               renderer.addVertex(-texWidth / 2.0F + x, texHeight + y, -2.0F - extrude, texX, texHeight + texY);
               renderer.addVertex(texWidth / 2.0F + x, texHeight + y, -2.0F, texWidth + texX, texHeight + texY);
               renderer.addVertex(texWidth / 2.0F + x, y, -2.0F, texWidth + texX, texY);
               renderer.build();
               y += 2.0F;
               texY += 2.0F;
               renderer.startBuildingQuads();
               renderer.addVertex(defTexWidth / 2.0F, y, -2.0F - extrude, defTexWidth + defTexX, texY);
               renderer.addVertex(-defTexWidth / 2.0F, y, -2.0F - extrude, defTexX, texY);
               renderer.addVertex(-defTexWidth / 2.0F, texHeight + y, -2.0F - extrude, defTexX, texHeight + texY);
               renderer.addVertex(defTexWidth / 2.0F, texHeight + y, -2.0F - extrude, defTexWidth + defTexX, texHeight + texY);
               renderer.build();
               texWidth = 4.0F - defTexWidth / 2.0F;
               x = -(texWidth + defTexWidth) / 2.0F;
               texX = 20.0F;
               renderer.startBuildingQuads();
               renderer.addVertex(texWidth / 2.0F + x, y, -2.0F - extrude, texWidth + texX, texY);
               renderer.addVertex(-texWidth / 2.0F + x, y, -2.0F, texX, texY);
               renderer.addVertex(-texWidth / 2.0F + x, texHeight + y, -2.0F, texX, texHeight + texY);
               renderer.addVertex(texWidth / 2.0F + x, texHeight + y, -2.0F - extrude, texWidth + texX, texHeight + texY);
               renderer.build();
               texWidth = 4.0F - defTexWidth / 2.0F;
               x = (texWidth + defTexWidth) / 2.0F;
               texX = 28.0F - (8.0F - defTexWidth) / 2.0F;
               renderer.startBuildingQuads();
               renderer.addVertex(-texWidth / 2.0F + x, y, -2.0F - extrude, texX, texY);
               renderer.addVertex(-texWidth / 2.0F + x, texHeight + y, -2.0F - extrude, texX, texHeight + texY);
               renderer.addVertex(texWidth / 2.0F + x, texHeight + y, -2.0F, texWidth + texX, texHeight + texY);
               renderer.addVertex(texWidth / 2.0F + x, y, -2.0F, texWidth + texX, texY);
               renderer.build();
               y += 2.0F;
               texY += 2.0F;
               renderer.startBuildingQuads();
               renderer.addVertex(defTexWidth / 2.0F, y, -2.0F - extrude, defTexWidth + defTexX, texY);
               renderer.addVertex(-defTexWidth / 2.0F, y, -2.0F - extrude, defTexX, texY);
               renderer.addVertex(-defTexWidth / 2.0F, texHeight + y, -2.0F, defTexX, texHeight + texY);
               renderer.addVertex(defTexWidth / 2.0F, texHeight + y, -2.0F, defTexWidth + defTexX, texHeight + texY);
               renderer.build();
               texWidth = 4.0F - defTexWidth / 2.0F;
               x = -(texWidth + defTexWidth) / 2.0F;
               texX = 20.0F;
               renderer.startBuildingQuads();
               renderer.addVertex(-texWidth / 2.0F + x, y, -2.0F, texX, texY);
               renderer.addVertex(-texWidth / 2.0F + x, texHeight + y, -2.0F, texX, texHeight + texY);
               renderer.addVertex(texWidth / 2.0F + x, texHeight + y, -2.0F, texWidth + texX, texHeight + texY);
               renderer.addVertex(texWidth / 2.0F + x, y, -2.0F - extrude, texWidth + texX, texY);
               renderer.build();
               texWidth = 4.0F - defTexWidth / 2.0F;
               x = (texWidth + defTexWidth) / 2.0F;
               texX = 28.0F - (8.0F - defTexWidth) / 2.0F;
               renderer.startBuildingQuads();
               renderer.addVertex(texWidth / 2.0F + x, y, -2.0F, texWidth + texX, texY);
               renderer.addVertex(-texWidth / 2.0F + x, y, -2.0F - extrude, texX, texY);
               renderer.addVertex(-texWidth / 2.0F + x, texHeight + y, -2.0F, texX, texHeight + texY);
               renderer.addVertex(texWidth / 2.0F + x, texHeight + y, -2.0F, texWidth + texX, texHeight + texY);
               renderer.build();
            }
         }

         return new ShapeRenderer[][]{base, overlay};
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
         if ((!hand || this.anchor == BodyPart.RIGHT_ARM) && renderer.isPassTextured(pass)) {
            ModelPart r = this.anchor.getPart(model);
            if (r.visible && !r.skipDraw) {
               EffectRenderState s = state();
               PoseStack pose = s.pose;
               this.pushAlpha(this.opacity, true, true);
               int glint = pass == 2 ? 1 : 0;
               float sc = 1.1F;
               this.pushTexture();
               renderer.bindDefaultTexture(pass);
               this.pushCull(true);
               if (s.alpha > 0.0F) {
                  VertexConsumer buffer = s.buffers.getBuffer(s.renderType());
                  pose.pushPose();
                  r.translateAndRotate(pose);
                  this.base[glint].render(pose, buffer, s.packedLight(), s.overlay, s.color(), scale);
                  // Port: o offsetX/Y/Z do ModelRenderer não existe no ModelPart (era sempre zero aqui).
                  pose.translate(r.x * scale, r.y * scale, r.z * scale);
                  pose.scale(sc, sc, sc);
                  pose.translate(-r.x * scale, -r.y * scale, -r.z * scale);
                  pose.translate(0.0F, -0.5F * scale, 0.0F);
                  this.overlay[glint].render(pose, buffer, s.packedLight(), s.overlay, s.color(), scale);
                  pose.popPose();
               }

               this.popCull();
               this.popTexture();
               this.popAlpha();
            }
         }
      }
   }
}
