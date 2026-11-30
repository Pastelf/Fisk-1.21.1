package com.fiskmods.heroes.mixin.client;

import com.fiskmods.heroes.client.model.ModelHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Era o transformer de RenderPlayer.rotateCorpse: depois da rotação vanilla do corpo, as saídas "rotate"/"translate"
 * das animações do traje giram o corpo inteiro (ModelHelper.rotateCorpse). E o renderHand marca o setupAnim do braço
 * em 1ª pessoa, para as animações do corpo não entrarem nele.
 */
@Mixin(PlayerRenderer.class)
public abstract class MixinPlayerRenderer {
   @Inject(method = "setupRotations(Lnet/minecraft/client/player/AbstractClientPlayer;Lcom/mojang/blaze3d/vertex/PoseStack;FFFF)V", at = @At("TAIL"))
   private void fiskheroes$rotateCorpse(AbstractClientPlayer player, PoseStack poseStack, float bob, float yBodyRot, float partialTick, float scale, CallbackInfo ci) {
      ModelHelper.rotateCorpse(player, poseStack, partialTick);
   }

   @Inject(method = "renderHand", at = @At("HEAD"))
   private void fiskheroes$renderHandPre(CallbackInfo ci) {
      ModelHelper.renderingHand = true;
   }

   @Inject(method = "renderHand", at = @At("RETURN"))
   private void fiskheroes$renderHandPost(CallbackInfo ci) {
      ModelHelper.renderingHand = false;
   }
}
