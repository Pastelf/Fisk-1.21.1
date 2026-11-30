package com.fiskmods.heroes.mixin;

import com.fiskmods.heroes.asm.ASMHooks;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Era parte do transformer de Entity.moveEntity (CTEntity): o gancho moveEntityStepDown, logo depois das colisões.
 * STUB(port): o resto do CTEntity (noClipCollide e as colisões do phasing) entra com a intangibilidade.
 */
@Mixin(Entity.class)
public abstract class MixinEntity {
   @Inject(method = "collide", at = @At("RETURN"), cancellable = true)
   private void fiskheroes$moveEntityStepDown(Vec3 movement, CallbackInfoReturnable<Vec3> cir) {
      Vec3 collided = cir.getReturnValue();
      Vec3 result = ASMHooks.moveEntityStepDown((Entity)(Object)this, movement, collided);
      if (result != collided) {
         cir.setReturnValue(result);
      }
   }
}
