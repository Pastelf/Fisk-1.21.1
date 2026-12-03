package com.fiskmods.heroes.common.event.hero;

import com.fiskmods.heroes.client.SHResourceHandler;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.client.render.hero.property.RenderPropTrail;
import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.speedster.TrailHandler;
import com.fiskmods.heroes.util.Phase;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/**
 * O lado cliente do tick do traje: as propriedades e recursos dos renderers (rastro, tremor da câmera...) e os raios
 * em volta.
 * STUB(port): só o tick e a limpeza das capas (Cape.CAPES); os eventos de render (onRenderLivingPre/Post com o HeroEffectPipeline,
 * Specials, o nome acima da cabeça) entram com os efeitos.
 */
public enum ClientSuitHandler {
   INSTANCE;

   private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

   public static void tick(LivingEntity entity, HeroIteration iter, Phase phase) {
      boolean flag = true;
      if (iter != null) {
         HeroRenderer renderer = HeroRenderer.get(iter, entity);
         renderer.onClientTick(entity, iter, -1, phase);
         if (phase == Phase.START) {
            flag = renderer.getProp(RenderPropTrail.class, entity) == null;
         }
      } else {
         for (int i = 0; i < 4; i++) {
            ItemStack stack = entity.getItemBySlot(SLOTS[i]);
            if ((iter = HeroTracker.getHeroIterFromArmor(stack)) != null) {
               HeroRenderer.get(iter, entity).onClientTick(entity, iter, i, phase);
            }
         }
      }

      if (flag && StatusEffect.has(entity, StatEffect.VELOCITY_9)) {
         TrailHandler.tick(entity, SHResourceHandler.getV9Trail(), phase, Vars.SPEEDING.get(entity));
      }

      if (phase == Phase.START) {
         // A capa que não foi atualizada pela física neste tick (o herói tirou o traje) sai do mapa.
         com.fiskmods.heroes.client.render.Cape cape = com.fiskmods.heroes.client.render.Cape.CAPES.get(entity.getUUID());
         if (cape != null) {
            if (!cape.wasUpdated) {
               com.fiskmods.heroes.client.render.Cape.CAPES.remove(entity.getUUID());
            }

            cape.wasUpdated = false;
         }

         TrailHandler.tickLightning(entity);
      }
   }
}
