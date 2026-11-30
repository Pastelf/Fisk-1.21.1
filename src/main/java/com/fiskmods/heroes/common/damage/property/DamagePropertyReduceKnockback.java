package com.fiskmods.heroes.common.damage.property;

import com.fiskmods.heroes.client.pack.json.JsonType;
import com.fiskmods.heroes.client.pack.json.NBTType;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public class DamagePropertyReduceKnockback extends DamageProperty<Float> {
   public DamagePropertyReduceKnockback() {
      super(JsonType.FLOAT, NBTType.FLOAT);
   }

   @Override
   public float pre(Entity target, Entity attacker, Float value, DamageSource source, float damage, boolean hasNotify, ByteBuf buf) {
      Vec3 motion = target.getDeltaMovement();
      buf.writeDouble(motion.x);
      buf.writeDouble(motion.y);
      buf.writeDouble(motion.z);
      return damage;
   }

   @Override
   public void post(Entity target, Entity attacker, Float value, DamageSource source, boolean success, boolean hasNotify, ByteBuf buf) {
      double[] prev = new double[]{buf.readDouble(), buf.readDouble(), buf.readDouble()};
      if (success) {
         Vec3 motion = target.getDeltaMovement();
         target.setDeltaMovement(
            motion.x - (motion.x - prev[0]) * (double)value.floatValue(),
            motion.y - (motion.y - prev[1]) * (double)value.floatValue(),
            motion.z - (motion.z - prev[2]) * (double)value.floatValue()
         );
      }
   }
}
