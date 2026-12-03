package com.fiskmods.heroes.common.event;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.attribute.SHAttributes;
import com.fiskmods.heroes.common.hero.speedster.SpeedsterHelper;
import com.fiskmods.heroes.util.SHClientUtils;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;
import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.client.render.hero.effect.js.HeroEffectPipeline;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

/**
 * Só do cliente; registrado no barramento do jogo pelo FiskHeroesClient.
 * STUB(port): por enquanto só o FOV; o resto do ClientRenderHandler (render tick, câmera, HUD...) entra na Fase 5.
 */
public enum ClientRenderHandler {
   INSTANCE;

   /**
    * Era onFOVUpdate(FOVUpdateEvent). Sem isto o vanilla abre o FOV na proporção da velocidade, e com a
    * supervelocidade a tela vira um túnel; o original refazia a conta sem o modificador do speedster e somava um
    * pouco conforme o quanto o jogador está perto da velocidade máxima.
    */
   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public void onFOVUpdate(ComputeFovModifierEvent event) {
      Player player = event.getPlayer();
      float newfov = event.getNewFovModifier();
      AttributeInstance attr = player.getAttribute(Attributes.MOVEMENT_SPEED);
      AttributeModifier modifier = attr != null ? attr.getModifier(SHAttributes.UUID_SPEEDSTER_MOD) : null;
      if (modifier != null) {
         attr.removeModifier(modifier.id());
         double speed = attr.getValue();
         attr.addTransientModifier(modifier);
         float walkSpeed = player.getAbilities().getWalkingSpeed();
         newfov = player.getAbilities().flying ? 1.1F : 1.0F;
         newfov = (float)((double)newfov * ((speed / (double)walkSpeed + 1.0) / 2.0));
         double vel = SHClientUtils.getCurrMotion(player).length();
         double topSpeed = Vars.SPEED.get(player) < 1 ? 1.0 : (double)(SpeedsterHelper.getPlayerTopSpeed(player) * 50.0F / 60.0F / 60.0F);
         newfov = (float)((double)newfov + 0.5 * Math.min(vel / topSpeed, 1.0));
         if (walkSpeed == 0.0F || Float.isNaN(newfov) || Float.isInfinite(newfov)) {
            newfov = 1.0F;
         }

         if (player.isUsingItem() && player.getUseItem().is(Items.BOW)) {
            float f1 = (float)player.getTicksUsingItem() / 20.0F;
            if (f1 > 1.0F) {
               f1 = 1.0F;
            } else {
               f1 *= f1;
            }

            newfov *= 1.0F - f1 * 0.15F;
         }
      }

      if (SpeedsterHelper.isOnTreadmill(player)) {
         newfov += 0.5F;
      }

      newfov = newfov + Vars.WEB_SWINGING_TIMER.interpolate(player) * 0.5F * (1.0F - Vars.WEB_RAPPEL_TIMER.interpolate(player));
      // STUB(port): o zoom do arco composto (compoundBow) e o ajuste do arco pelo BOW_DRAWBACK entram com os itens.
      event.setNewFovModifier(newfov);
   }

   private static final EquipmentSlot[] SUIT_SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

   /**
    * Parte do onRenderPlayerPre do original: com fixHatLayer, a camada de chapéu da skin era trocada por uma achatada
    * (ModelRendererHatLayer), para não aparecer por cima do capacete.
    * Port: aqui ela é escondida. E as skins da 1.8+ têm também jaqueta, mangas e calça (0,25 de inflação), que ficariam
    * por fora da base do traje (0,05); essas camadas não existiam no 1.7.10. Então cada parte coberta pelo traje
    * esconde a camada da skin correspondente. O PlayerRenderer reaplica a visibilidade a cada quadro (setModelProperties,
    * antes deste evento), então não é preciso desfazer no Post.
    * STUB(port): o resto do onRenderPlayerPre (o item duplo).
    */
   /**
    * Abre a fila de efeitos dos renderers para este jogador (o push do RenderPlayer do original). Na prioridade mais
    * baixa, para só abrir se ninguém cancelou o render (cancelado, o Post não vem e a fila não fecharia).
    */
   @SubscribeEvent(priority = EventPriority.LOWEST)
   public void onRenderPlayerPushEffects(RenderPlayerEvent.Pre event) {
      HeroEffectPipeline.push();
   }

   @SubscribeEvent
   public void onRenderPlayerPost(RenderPlayerEvent.Post event) {
      HeroEffectPipeline.pop();
   }

   @SubscribeEvent
   public void onRenderPlayerPre(RenderPlayerEvent.Pre event) {
      Player player = event.getEntity();
      PlayerModel<AbstractClientPlayer> model = event.getRenderer().getModel();
      // STUB(port): a exceção de quem tem a visão marciana, a invisibilidade (Vars.INVISIBLE) e o efeito STEALTH
      if (Vars.SHADOWFORM_TIMER.interpolate(player) >= 1.0F) {
         event.setCanceled(true);
         return;
      }

      HeroIteration heroIter = HeroTracker.iter(player);
      if (heroIter != null && !HeroRenderer.get(heroIter, player).shouldRenderDefaultModel(player, 1)) {
         // Port: o original jogava as partes para longe (offsetY 256) e as devolvia no Post; aqui o PlayerRenderer
         // reaplica a visibilidade a cada quadro. O slot era o model.armorSlot que tivesse ficado; aqui, o peito.
         model.setAllVisible(false);
      }

      for (int slot = 0; slot < SUIT_SLOTS.length; slot++) {
         ItemStack stack = player.getItemBySlot(SUIT_SLOTS[slot]);
         HeroIteration iter = HeroTracker.getHeroIterFromArmor(stack);
         if (iter == null || FiskHeroes.proxy.getArmorTexture(stack, player, slot) == null) {
            continue;
         }

         HeroRenderer renderer = HeroRenderer.get(iter, player);
         if (renderer.fixHatLayer(player, slot)) {
            model.hat.visible = false;
         }

         if (renderer.showModel(BodyPart.BODY, slot)) {
            model.jacket.visible = false;
         }
         if (renderer.showModel(BodyPart.RIGHT_ARM, slot)) {
            model.rightSleeve.visible = false;
         }
         if (renderer.showModel(BodyPart.LEFT_ARM, slot)) {
            model.leftSleeve.visible = false;
         }
         if (renderer.showModel(BodyPart.RIGHT_LEG, slot)) {
            model.rightPants.visible = false;
         }
         if (renderer.showModel(BodyPart.LEFT_LEG, slot)) {
            model.leftPants.visible = false;
         }
      }
   }
}
