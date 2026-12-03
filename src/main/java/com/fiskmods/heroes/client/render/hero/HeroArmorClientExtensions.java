package com.fiskmods.heroes.client.render.hero;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.ItemHeroArmor;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

/**
 * O traje no corpo. Port: era o ItemHeroArmor.getArmorModel do 1.7.10, que devolvia o ModelBipedMultiLayer do
 * renderer com as partes da peça; na 1.21 o item ganha uma extensão de cliente e o HumanoidArmorLayer do vanilla
 * desenha o modelo com a textura do ItemHeroArmor.getArmorTexture.
 * Sem textura do traje (herói sem renderer ou textura que não está nos recursos), fica o modelo vanilla.
 * STUB(port): as poses do modelo (isSneak, aimedBow, heldItemLeft/Right...) vêm do modelo do jogador pelo
 * copyPropertiesTo; o caso do Battlegear2 saiu com a compat.
 */
public class HeroArmorClientExtensions implements IClientItemExtensions {
   public static final HeroArmorClientExtensions INSTANCE = new HeroArmorClientExtensions();

   @Override
   @SuppressWarnings({"unchecked", "rawtypes"})
   public Model getGenericArmorModel(LivingEntity entity, ItemStack stack, EquipmentSlot equipmentSlot, HumanoidModel<?> original) {
      if (!(stack.getItem() instanceof ItemHeroArmor item)) {
         return original;
      }

      int slot = item.armorType;
      HeroIteration iter = HeroTracker.getHeroIterFromArmor(stack);
      if (iter == null || FiskHeroes.proxy.getArmorTexture(stack, entity, slot) == null) {
         return original;
      }

      HeroRenderer renderer = HeroRenderer.get(iter, entity);
      ModelBipedMultiLayer model = ModelBipedMultiLayer.get();
      ((HumanoidModel)original).copyPropertiesTo(model);
      model.armorSlot = slot;
      model.renderer = renderer;
      renderer.setupRenderLayers(model, slot);
      if (renderer instanceof HeroRendererJS js) {
         js.preRender(entity, slot, false);
      }

      if (renderer.getOpacity(entity, slot) < 1.0F) {
         // o traje translúcido é desenhado pelo HeroEffectLayer; aqui a peça não desenha nada
         for (BodyPart part : BodyPart.values()) {
            part.getPart(model).visible = false;
         }
      }

      return model;
   }
}
