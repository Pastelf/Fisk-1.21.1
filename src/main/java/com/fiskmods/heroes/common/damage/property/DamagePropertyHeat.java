package com.fiskmods.heroes.common.damage.property;

import com.fiskmods.heroes.client.pack.json.JsonType;
import com.fiskmods.heroes.client.pack.json.NBTType;
import com.fiskmods.heroes.common.hero.modifier.ModifierMetalSkin;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public class DamagePropertyHeat extends DamageProperty<Integer> {
   public DamagePropertyHeat() {
      super(JsonType.INTEGER, NBTType.INTEGER);
   }

   @Override
   public void post(Entity target, Entity attacker, Integer value, DamageSource source, boolean success, boolean hasNotify, ByteBuf buf) {
      if (target instanceof LivingEntity living) {
         ModifierMetalSkin.applyHeat(living, e -> value, !hasNotify);
      }
   }
}
