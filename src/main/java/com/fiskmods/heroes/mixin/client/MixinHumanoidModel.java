package com.fiskmods.heroes.mixin.client;

import com.fiskmods.heroes.client.model.ModelHelper;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Era o transformer de ModelBiped.setRotationAngles: no fim da pose vanilla, as animações do traje mexem nas partes
 * (ModelHelper.setRotationAngles). O PlayerModel copia o resultado para as mangas, a jaqueta e a calça logo depois, e o
 * traje copia do modelo do jogador.
 */
@Mixin(HumanoidModel.class)
public abstract class MixinHumanoidModel<T extends LivingEntity> {
   @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
   private void fiskheroes$setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
      ModelHelper.setRotationAngles((HumanoidModel<?>)(Object)this, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, entity);
   }
}
