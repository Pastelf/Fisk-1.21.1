package com.fiskmods.heroes.common.damage.property;

import com.fiskmods.heroes.client.pack.json.JsonType;
import com.fiskmods.heroes.client.pack.json.NBTType;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.EnderDragonPart;

public class DamagePropertyCooldown extends DamageProperty<Integer> {
   /** Port: o maxHurtResistantTime da 1.7.10 sumiu; a 1.21 dá 20 ticks de invulnerabilidade depois de cada golpe. */
   public static final int MAX_HURT_RESISTANT_TIME = 20;

   public DamagePropertyCooldown() {
      super(JsonType.INTEGER, NBTType.INTEGER);
   }

   @Override
   public int priority() {
      return 1;
   }

   @Override
   public float pre(Entity target, Entity attacker, Integer value, DamageSource source, float damage, boolean hasNotify, ByteBuf buf) {
      if (target instanceof EnderDragonPart part) {
         target = part.parentMob;
      }

      if (value == 0) {
         target.invulnerableTime = 0;
      } else if (target instanceof LivingEntity && target.invulnerableTime <= MAX_HURT_RESISTANT_TIME - value) {
         target.invulnerableTime = 0;
      }

      return damage;
   }
}
