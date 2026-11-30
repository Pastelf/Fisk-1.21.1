package com.fiskmods.heroes.common.damage.property;

import com.fiskmods.heroes.client.pack.json.JsonType;
import com.fiskmods.heroes.client.pack.json.NBTType;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;

public class DamagePropertyCookEntity extends DamageProperty<Boolean> {
   public DamagePropertyCookEntity() {
      super(JsonType.BOOLEAN, NBTType.BOOLEAN);
   }

   @Override
   public float pre(Entity target, Entity attacker, Boolean value, DamageSource source, float damage, boolean hasNotify, ByteBuf buf) {
      if (value) {
         buf.writeBoolean(target.isOnFire());
         target.igniteForSeconds(1.0F);
      }

      return damage;
   }

   @Override
   public void post(Entity target, Entity attacker, Boolean value, DamageSource source, boolean success, boolean hasNotify, ByteBuf buf) {
      if (value && !buf.readBoolean()) {
         target.clearFire();
      }
   }
}
