package com.fiskmods.heroes.mixin;

import com.fiskmods.heroes.asm.ASMHooks;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Era parte do transformer de EntityLivingBase (CTEntityLivingBase): o gancho no começo do moveEntityWithHeading, que
 * troca o movimento do vanilla pelo dos poderes (voo). Na 1.21 é o travel; o x e o z do vetor são o strafe e o forward.
 * O Player.travel chama este depois do ajuste de nado e do voo do criativo (que o voo do mod desliga).
 */
@Mixin(LivingEntity.class)
public abstract class MixinLivingEntity {
   @Inject(method = "travel", at = @At("HEAD"), cancellable = true)
   private void fiskheroes$moveEntityWithHeading(Vec3 travelVector, CallbackInfo ci) {
      if (ASMHooks.moveEntityWithHeading((LivingEntity)(Object)this, (float)travelVector.x, (float)travelVector.z)) {
         ci.cancel();
      }
   }
}
