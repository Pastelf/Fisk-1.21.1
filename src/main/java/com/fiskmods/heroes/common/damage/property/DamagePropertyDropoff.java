package com.fiskmods.heroes.common.damage.property;

import com.fiskmods.heroes.client.pack.json.JsonType;
import com.fiskmods.heroes.client.pack.json.NBTType;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public class DamagePropertyDropoff extends DamageProperty<Float> {
   public DamagePropertyDropoff() {
      super(JsonType.FLOAT, NBTType.FLOAT);
   }

   @Override
   public float pre(Entity target, Entity attacker, Float value, DamageSource source, float damage, boolean hasNotify, ByteBuf buf) {
      if (target instanceof LivingEntity && target.invulnerableTime > 0) {
         damage *= 1.0F - value * (float)target.invulnerableTime / (float)DamagePropertyCooldown.MAX_HURT_RESISTANT_TIME;
      }

      return damage;
   }
}
