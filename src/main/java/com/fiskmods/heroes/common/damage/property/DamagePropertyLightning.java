package com.fiskmods.heroes.common.damage.property;

import com.fiskmods.heroes.client.pack.json.JsonType;
import com.fiskmods.heroes.client.pack.json.NBTType;
import io.netty.buffer.ByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.EventHooks;

public class DamagePropertyLightning extends DamageProperty<Float> {
   public DamagePropertyLightning() {
      super(JsonType.FLOAT, NBTType.FLOAT);
   }

   @Override
   public int priority() {
      return -1;
   }

   /** Port: o thunderHit da 1.21 pede o ServerLevel, então o raio só cai no servidor. */
   @Override
   public float pre(Entity target, Entity attacker, Float value, DamageSource source, float damage, boolean hasNotify, ByteBuf buf) {
      if (Math.random() < (double)value.floatValue() && target instanceof LivingEntity entity && target.level() instanceof ServerLevel level) {
         LightningBolt lightning = EntityType.LIGHTNING_BOLT.create(level);
         if (lightning == null) {
            return damage;
         }

         lightning.setPos(0.0, -1024.0, 0.0);
         MobEffectInstance effect = entity.getEffect(MobEffects.FIRE_RESISTANCE);
         boolean flag = target.isOnFire();
         if (effect == null) {
            entity.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 10));
         }

         if (!EventHooks.onEntityStruckByLightning(target, lightning)) {
            target.thunderHit(level, lightning);
         }

         if (!target.isAlive()) {
            return 0.0F;
         }

         entity.removeEffect(MobEffects.FIRE_RESISTANCE);
         if (effect != null) {
            entity.addEffect(effect);
         }

         if (!flag) {
            target.clearFire();
         }
      }

      return damage;
   }
}
