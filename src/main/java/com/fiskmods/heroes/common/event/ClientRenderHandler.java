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
}
