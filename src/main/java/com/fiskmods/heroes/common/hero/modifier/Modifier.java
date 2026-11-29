package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.predicate.DataPredicate;
import com.fiskmods.heroes.common.registry.FiskRegistryEntry;
import net.minecraft.world.entity.LivingEntity;

/**
 * STUB(port): só as constantes (sem as subclasses, propriedades e sons) para as DataVars compilarem.
 * A classe completa, com os 60 modifiers e o ModifierRegistry, entra na camada 4.
 */
public class Modifier extends FiskRegistryEntry<Modifier> implements DataPredicate {
   public static final Modifier ARCHERY = new Modifier();
   public static final Modifier ARROW_CATCHING = new Modifier();
   public static final Modifier BLADE = new Modifier();
   public static final Modifier CACTUS_RECRUITMENT = new Modifier();
   public static final Modifier CHARGED_BEAM = new Modifier();
   public static final Modifier CHARGED_PUNCH = new Modifier();
   public static final Modifier CONTROLLED_FLIGHT = new Modifier();
   public static final Modifier COOLDOWN = new Modifier();
   public static final Modifier CRYO_CHARGE = new Modifier();
   public static final Modifier CRYOBALL = new Modifier();
   public static final Modifier DAMAGE_BONUS = new Modifier();
   public static final Modifier DAMAGE_IMMUNITY = new Modifier();
   public static final Modifier DAMAGE_RESISTANCE = new Modifier();
   public static final Modifier DAMAGE_WEAKNESS = new Modifier();
   public static final Modifier EARTHQUAKE = new Modifier();
   public static final Modifier ENERGY_BLAST = new Modifier();
   public static final Modifier ENERGY_BOLT = new Modifier();
   public static final Modifier ENERGY_MANIPULATION = new Modifier();
   public static final Modifier ENERGY_PROJECTION = new Modifier();
   public static final Modifier EQUIPMENT = new Modifier();
   public static final Modifier ETERNIUM_WEAKNESS = new Modifier();
   public static final Modifier FIREBALL = new Modifier();
   public static final Modifier FIRE_IMMUNITY = new Modifier();
   public static final Modifier FIRE_RESISTANCE = new Modifier();
   public static final Modifier FIRE_WEAKNESS = new Modifier();
   public static final Modifier FLAME_BLAST = new Modifier();
   public static final Modifier FLIGHT = new Modifier();
   public static final Modifier FROST_WALKING = new Modifier();
   public static final Modifier GLIDING = new Modifier();
   public static final Modifier GRAVITY_MANIPULATION = new Modifier();
   public static final Modifier GROUND_SMASH = new Modifier();
   public static final Modifier HEALING_FACTOR = new Modifier();
   public static final Modifier HEAT_VISION = new Modifier();
   public static final Modifier HOVER = new Modifier();
   public static final Modifier ICICLES = new Modifier();
   public static final Modifier INTANGIBILITY = new Modifier();
   public static final Modifier INVISIBILITY = new Modifier();
   public static final Modifier LEAPING = new Modifier();
   public static final Modifier LIGHTNING_CAST = new Modifier();
   public static final Modifier METAL_SKIN = new Modifier();
   public static final Modifier POTION_IMMUNITY = new Modifier();
   public static final Modifier POTION_RETENTION = new Modifier();
   public static final Modifier PROJECTILE_IMMUNITY = new Modifier();
   public static final Modifier PROPELLED_FLIGHT = new Modifier();
   public static final Modifier REGENERATION = new Modifier();
   public static final Modifier REPULSOR_BLAST = new Modifier();
   public static final Modifier SENTRY_MODE = new Modifier();
   public static final Modifier SHADOWDOME = new Modifier();
   public static final Modifier SHADOWFORM = new Modifier();
   public static final Modifier SHAPE_SHIFTING = new Modifier();
   public static final Modifier SHIELD = new Modifier();
   public static final Modifier SHIELD_THROWING = new Modifier();
   public static final Modifier SIZE_MANIPULATION = new Modifier();
   public static final Modifier SLOW_MOTION = new Modifier();
   public static final Modifier SONIC_WAVES = new Modifier();
   public static final Modifier SPEED_DISINTEGRATION = new Modifier();
   public static final Modifier SPELLCASTING = new Modifier();
   public static final Modifier SPIKE_BURST = new Modifier();
   public static final Modifier SUPER_SPEED = new Modifier();
   public static final Modifier TELEKINESIS = new Modifier();
   public static final Modifier TELEPORTATION = new Modifier();
   public static final Modifier TENTACLES = new Modifier();
   public static final Modifier THORNS = new Modifier();
   public static final Modifier TRANSFORMATION = new Modifier();
   public static final Modifier WALL_CRAWLING = new Modifier();
   public static final Modifier WATER_BREATHING = new Modifier();
   public static final Modifier WEB_SWINGING = new Modifier();
   public static final Modifier WEB_ZIP = new Modifier();

   // STUB(port): sem registro nem propriedades até a camada 4
   public static Modifier getModifierFromName(String key) {
      return null;
   }

   public String getName() {
      return this.delegate.name();
   }

   public java.util.Map<com.fiskmods.heroes.common.hero.power.PowerProperty, Object> getProperties() {
      return java.util.Map.of();
   }

   public void init(com.fiskmods.heroes.common.hero.power.ModifierEntry entry) {
   }

   public void onUpdate(LivingEntity entity, com.fiskmods.heroes.common.hero.Hero hero, com.fiskmods.heroes.common.hero.power.ModifierEntry modifier, com.fiskmods.heroes.util.Phase phase, boolean enabled) {
   }

   public boolean isActive(LivingEntity entity) {
      return true;
   }

   @Override
   public boolean test(LivingEntity entity, HeroIteration iter) {
      return iter != null && iter.hero.hasEnabledModifier(entity, this);
   }
}
