package com.fiskmods.heroes.common.damage.property;

import com.fiskmods.heroes.client.pack.json.JsonType;
import com.fiskmods.heroes.client.pack.json.NBTType;
import io.netty.buffer.ByteBuf;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public class DamagePropertyKnockback extends DamageProperty<Float> {
   public DamagePropertyKnockback() {
      super(JsonType.FLOAT, NBTType.FLOAT);
   }

   @Override
   public void post(Entity target, Entity attacker, Float value, DamageSource source, boolean success, boolean hasNotify, ByteBuf buf) {
      if (success && attacker != null) {
         double d0 = attacker.getX() - target.getX();

         double d1;
         for (d1 = attacker.getZ() - target.getZ(); d0 * d0 + d1 * d1 < 1.0E-4; d1 = (Math.random() - Math.random()) * 0.01) {
            d0 = (Math.random() - Math.random()) * 0.01;
         }

         float f1 = (float)Mth.length(d0, d1);
         Vec3 motion = target.getDeltaMovement().scale(0.5);
         target.hasImpulse = true;
         target.setDeltaMovement(
            motion.x - d0 / (double)f1 * (double)value.floatValue(),
            Math.min(motion.y + (double)value.floatValue(), 0.4),
            motion.z - d1 / (double)f1 * (double)value.floatValue()
         );
      }
   }
}
