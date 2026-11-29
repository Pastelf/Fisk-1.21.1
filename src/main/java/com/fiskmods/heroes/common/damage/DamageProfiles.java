package com.fiskmods.heroes.common.damage;

import com.fiskmods.heroes.common.damage.property.DamageProperty;
import com.fiskmods.heroes.common.damage.type.DamageType;

public interface DamageProfiles {
   DamageProfile DEFAULT = new DamageProfile(1.0F).put(DamageType.BLUNT, 1.0F);
   DamageProfile ATMOSPHERIC_SPELL = new DamageProfile(2.0F).put(DamageType.MAGIC, 1.0F);
   DamageProfile BATARANG = new DamageProfile(8.0F)
      .put(DamageType.SHURIKEN, 1.0F)
      .put(DamageProperty.DAMAGE_DROPOFF, Float.valueOf(0.6F))
      .put(DamageProperty.HIT_COOLDOWN, 0);
   DamageProfile CHARGED_BEAM = new DamageProfile(7.0F)
      .put(DamageType.ENERGY, 1.0F)
      .put(DamageType.FIRE, 0.5F)
      .put(DamageProperty.COOK_ENTITY, true)
      .put(DamageProperty.HEAT_TRANSFER, 20);
   DamageProfile COLD_BALL = new DamageProfile(9.0F).put(DamageType.COLD, 0.6F).put(DamageType.EXPLOSION, 0.4F);
   DamageProfile DWARF_STAR_EXPLOSION = new DamageProfile(10.0F).put(DamageType.EXPLOSION, 1.0F).put(DamageType.ENERGY, 0.5F);
   DamageProfile EARTHQUAKE = new DamageProfile(1.0F).put(DamageType.EXPLOSION, 1.0F);
   DamageProfile EARTH_CRACK = new DamageProfile(14.0F).put(DamageType.MAGIC, 1.0F);
   DamageProfile ELDRITCH_WHIP = new DamageProfile(5.0F).put(DamageType.MAGIC, 1.0F).put(DamageType.FIRE, 1.0F);
   DamageProfile ELDRITCH_WHIP_BURN = new DamageProfile(0.5F)
      .put(DamageType.MAGIC, 1.0F)
      .put(DamageType.FIRE, 1.0F)
      .put(DamageProperty.REDUCE_KNOCKBACK, Float.valueOf(1.0F));
   DamageProfile ENERGY_BLAST = new DamageProfile(12.0F).put(DamageType.ENERGY, 1.0F);
   DamageProfile ENERGY_DISCHARGE = new DamageProfile(12.0F)
      .put(DamageType.ENERGY, 1.0F)
      .put(DamageType.ELECTRICITY, 0.5F)
      .put(DamageProperty.COOK_ENTITY, true)
      .put(DamageProperty.LIGHTNING_STRIKE, Float.valueOf(0.05F));
   DamageProfile ENERGY_PROJ = new DamageProfile(3.0F)
      .put(DamageType.ENERGY, 1.0F)
      .put(DamageType.FIRE, 0.25F)
      .put(DamageProperty.COOK_ENTITY, true)
      .put(DamageProperty.HEAT_TRANSFER, 80);
   DamageProfile FIREBALL = new DamageProfile(6.0F)
      .put(DamageType.FIRE, 1.0F)
      .put(DamageProperty.COOK_ENTITY, true)
      .put(DamageProperty.IGNITE, 3)
      .put(DamageProperty.HEAT_TRANSFER, 20);
   DamageProfile FLAME_BLAST = new DamageProfile(5.0F)
      .put(DamageType.FIRE, 1.0F)
      .put(DamageProperty.COOK_ENTITY, true)
      .put(DamageProperty.IGNITE, 2)
      .put(DamageProperty.HEAT_TRANSFER, 160);
   DamageProfile FREEZE_GRENADE = new DamageProfile(16.0F).put(DamageType.COLD, 0.5F).put(DamageType.EXPLOSION, 0.6F);
   DamageProfile GRENADE = new DamageProfile(30.0F).put(DamageType.EXPLOSION, 1.0F);
   DamageProfile GROUND_SMASH = new DamageProfile(15.0F).put(DamageType.EXPLOSION, 1.0F);
   DamageProfile HEAT_VISION = new DamageProfile(7.0F).put(DamageType.FIRE, 1.0F).put(DamageProperty.COOK_ENTITY, true).put(DamageProperty.HEAT_TRANSFER, 140);
   DamageProfile ICICLE = new DamageProfile(4.0F)
      .put(DamageType.SHARP, 1.0F)
      .put(DamageType.COLD, 0.5F)
      .put(DamageProperty.REDUCE_KNOCKBACK, Float.valueOf(0.8F));
   DamageProfile IMPACT_WEB = new DamageProfile(5.0F)
      .put(DamageType.BLUNT, 1.0F)
      .put(DamageProperty.DAMAGE_DROPOFF, Float.valueOf(0.4F))
      .put(DamageProperty.HIT_COOLDOWN, 0);
   DamageProfile LASER_BOLT = new DamageProfile(6.0F).put(DamageType.ENERGY, 1.0F);
   DamageProfile LASER_BOLT_RIFLE = new DamageProfile(9.0F).put(DamageType.ENERGY, 1.0F);
   DamageProfile LASER_BOLT_SNIPER = new DamageProfile(15.0F).put(DamageType.ENERGY, 1.0F);
   DamageProfile LASER_BOLT_SUIT = new DamageProfile(10.5F).put(DamageType.ENERGY, 1.0F);
   DamageProfile LASER_BOLT_FT = new DamageProfile(1.0F).put(DamageType.ENERGY, 1.0F).put(DamageProperty.HIT_COOLDOWN, 0);
   DamageProfile LIGHTNING = new DamageProfile(10.0F)
      .put(DamageType.ELECTRICITY, 1.0F)
      .put(DamageProperty.COOK_ENTITY, true)
      .put(DamageProperty.LIGHTNING_STRIKE, Float.valueOf(0.15F));
   DamageProfile REPULSOR = new DamageProfile(12.0F)
      .put(DamageType.ENERGY, 1.0F)
      .put(DamageProperty.ADD_KNOCKBACK, Float.valueOf(1.0F))
      .put(DamageProperty.HIT_COOLDOWN, 0);
   DamageProfile SONIC_WAVES = new DamageProfile(7.0F).put(DamageType.SOUND, 1.0F);
   DamageProfile SPIKE = new DamageProfile(1.5F)
      .put(DamageType.CACTUS, 1.0F)
      .put(DamageType.SHARP, 1.0F)
      .put(DamageProperty.REDUCE_KNOCKBACK, Float.valueOf(0.75F));
   DamageProfile TENTACLE_JAB = new DamageProfile(8.0F)
      .put(DamageType.SHARP, 0.5F)
      .put(DamageType.BLUNT, 0.5F)
      .put(DamageProperty.DAMAGE_DROPOFF, Float.valueOf(0.6F))
      .put(DamageProperty.HIT_COOLDOWN, 0);
   DamageProfile TENTACLE_STRIKE = new DamageProfile(17.0F).put(DamageType.SHARP, 1.0F).put(DamageProperty.HIT_COOLDOWN, 0);
   DamageProfile THORNS = new DamageProfile(1.0F).put(DamageType.THORNS, 1.0F);
   DamageProfile THROWING_STARS = new DamageProfile(8.0F)
      .put(DamageType.SHURIKEN, 1.0F)
      .put(DamageProperty.DAMAGE_DROPOFF, Float.valueOf(0.6F))
      .put(DamageProperty.HIT_COOLDOWN, 0);
   DamageProfile ILLUSION_DRONE = new DamageProfile(1.5F).put(DamageType.BULLET, 1.0F).put(DamageProperty.REDUCE_KNOCKBACK, Float.valueOf(1.0F));
   DamageProfile GUN = bullet(new DamageProfile(1.0F), 0.5F);

   static DamageProfile bullet(DamageProfile profile, float knockback) {
      if (knockback < 1.0F) {
         profile.put(DamageProperty.REDUCE_KNOCKBACK, Float.valueOf(1.0F - knockback));
      }

      return profile.put(DamageType.BULLET, 1.0F).put(DamageProperty.HIT_COOLDOWN, 0);
   }
}
