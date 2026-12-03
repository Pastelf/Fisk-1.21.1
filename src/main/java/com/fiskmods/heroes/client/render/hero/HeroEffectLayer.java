package com.fiskmods.heroes.client.render.hero;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.render.hero.effect.js.EffectRenderState;
import com.fiskmods.heroes.client.render.hero.effect.js.HeroEffectPipeline;
import com.fiskmods.heroes.client.render.hero.effect.js.HeroEffectRenderer;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

/**
 * Port: o que o ModelBipedMultiLayer.render do original fazia depois do corpo de cada peça, numa camada do jogador
 * logo depois da armadura (o HumanoidArmorLayer desenha só a passada normal do traje): os efeitos da peça na passada
 * normal, as luzes do traje (setLights) com luz cheia, e os efeitos de novo na passada de brilho. No fim, os efeitos
 * transparentes (a fila "last") com o corpo todo à mostra, como no original.
 * STUB(port): as passadas de encantamento e de dano (no 1.21 o vermelho do dano já vem no overlay de cada vértice) e o
 * veneno de tutrídio (renderParts).
 */
@SuppressWarnings({"unchecked", "rawtypes"})
public class HeroEffectLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
   private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

   public HeroEffectLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
      super(parent);
   }

   @Override
   public void render(
      PoseStack pose,
      MultiBufferSource buffers,
      int light,
      AbstractClientPlayer player,
      float limbSwing,
      float limbSwingAmount,
      float partialTick,
      float ageInTicks,
      float netHeadYaw,
      float headPitch
   ) {
      HeroEffectPipeline.State pipeline = HeroEffectPipeline.get();
      if (pipeline == null) {
         return;
      }

      EffectRenderState state = new EffectRenderState(pose, buffers, light, LivingEntityRenderer.getOverlayCoords(player, 0.0F));
      ModelBipedMultiLayer model = ModelBipedMultiLayer.get();
      EffectRenderState prev = EffectRenderState.current;
      EffectRenderState.current = state;
      HeroRenderer lastRenderer = null;

      try {
         for (int slot = 0; slot < SLOTS.length; slot++) {
            ItemStack stack = player.getItemBySlot(SLOTS[slot]);
            HeroIteration iter = HeroTracker.getHeroIterFromArmor(stack);
            ResourceLocation texture;
            if (iter == null || (texture = FiskHeroes.proxy.getArmorTexture(stack, player, slot)) == null) {
               continue;
            }

            HeroRenderer renderer = HeroRenderer.get(iter, player);
            ((HumanoidModel)this.getParentModel()).copyPropertiesTo(model);
            model.armorSlot = slot;
            model.renderer = renderer;
            renderer.renderSlot = slot;
            renderer.setupRenderLayers(model, slot);
            this.renderPasses(renderer, model, player, slot, true, texture, pipeline.get(slot));
            if (slot == pipeline.lastSlot) {
               lastRenderer = renderer;
            }
         }

         if (lastRenderer instanceof HeroRendererJS js && !pipeline.getLast().isEmpty()) {
            int slot = pipeline.lastSlot;
            for (BodyPart part : BodyPart.values()) {
               part.getPart(model).visible = part != BodyPart.HEADWEAR || js.showModel(part, slot);
            }

            js.renderSlot = slot;
            this.renderPasses(js, model, player, slot, false, js.getDefaultTexture(HeroRenderer.Pass.BASE), pipeline.getLast());
         }
      } finally {
         EffectRenderState.current = prev;
      }
   }

   /** As passadas de uma peça. Na fila "last" (suit = false), só os efeitos, sem as luzes do traje. */
   private void renderPasses(HeroRenderer renderer, ModelBipedMultiLayer model, AbstractClientPlayer player, int slot, boolean suit, ResourceLocation texture, List<HeroEffectRenderer> effects) {
      EffectRenderState state = EffectRenderState.current;
      HeroRendererJS js = renderer instanceof HeroRendererJS r ? r : null;
      renderer.renderSlot = slot;
      state.opacity = renderer.getOpacity(player, slot);
      if (suit && state.opacity < 1.0F) {
         // Port: translúcido, o corpo do traje sai daqui; o HeroArmorClientExtensions o esconde da camada de armadura,
         // que só desenha opaco
         state.reset(false, texture);
         state.renderModel(model);
      }

      if (js != null) {
         state.reset(false, texture);
         js.renderEffects(effects, model, player, slot, HeroRenderer.Pass.BASE);
      }

      ResourceLocation lights = suit ? renderer.getLightsTexture(player, slot) : renderer.getDefaultTexture(HeroRenderer.Pass.GLOW);
      if (lights != null && suit) {
         state.reset(true, lights);
         state.renderModel(model);
      }

      if (js != null) {
         // sem luzes, o original deixava ligada a textura da passada normal
         state.reset(true, lights != null ? lights : texture);
         js.renderEffects(effects, model, player, slot, HeroRenderer.Pass.GLOW);
      }

      state.opacity = 1.0F;
   }
}
