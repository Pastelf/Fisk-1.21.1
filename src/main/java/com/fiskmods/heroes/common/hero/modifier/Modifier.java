package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.util.SHFormatHelper;
import com.fiskmods.heroes.client.pack.json.sound.SoundDispatcher;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.equipment.EquipmentSet;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.hero.power.prop.BarrelRoll;
import com.fiskmods.heroes.common.hero.power.prop.Climbing;
import com.fiskmods.heroes.common.hero.power.prop.Collision;
import com.fiskmods.heroes.common.hero.power.prop.Gliding;
import com.fiskmods.heroes.common.hero.power.prop.Grabbables;
import com.fiskmods.heroes.common.hero.power.prop.Leaping;
import com.fiskmods.heroes.common.hero.power.prop.Telekinesis;
import com.fiskmods.heroes.common.hero.power.prop.TentacleStrike;
import com.fiskmods.heroes.common.predicate.DataPredicate;
import com.fiskmods.heroes.common.registry.FiskRegistryEntry;
import com.fiskmods.heroes.common.shield.Coverage;
import com.fiskmods.heroes.common.shield.Shield;
import com.fiskmods.heroes.common.spell.SpellSet;
import com.fiskmods.heroes.util.Phase;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.Function;
import java.util.function.IntConsumer;
import java.util.stream.Collectors;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.locale.Language;

public class Modifier extends FiskRegistryEntry<Modifier> implements Comparable<Modifier>, DataPredicate {
   public static final Comparator<Modifier> COMPARATOR = Comparator.comparing(Modifier::getLocalizedName).thenComparing(Modifier::getName);
   public static final ModifierRegistry REGISTRY = new ModifierRegistry();
   public static final String FUNC_CAN_AIM = "canAim";
   public static final String KEY_AIM = "AIM";
   public static final Modifier ARCHERY = new ModifierArchery().addSounds();
   public static final Modifier ARROW_CATCHING = new ModifierArrowCatching().addSounds();
   public static final Modifier BLADE = new ModifierBlade().addSounds().addProperty(PowerProperty.IS_TOGGLE, true);
   public static final Modifier CACTUS_RECRUITMENT = new Modifier()
      .addSounds()
      .addProperty(PowerProperty.RANGE, 16.0F)
      .addProperty(PowerProperty.COOLDOWN_TIME, 5);
   public static final Modifier CHARGED_BEAM = new ModifierChargedBeam()
      .addSounds()
      .addProfile(DamageProfiles.CHARGED_BEAM)
      .addProperty(PowerProperty.CHARGE_TIME, 20)
      .addProperty(PowerProperty.DURATION, 40)
      .addProperty(PowerProperty.COOLDOWN_TIME, 40)
      .addProperty(PowerProperty.RANGE, 32.0F)
      .addProperty(PowerProperty.RADIUS, 0.1F)
      .addProperty(PowerProperty.CAN_DO_GRIEFING, true)
      .addProperty(PowerProperty.IS_TOGGLE, false);
   public static final Modifier CHARGED_PUNCH = new ModifierChargedPunch()
      .addSounds()
      .addProperty(PowerProperty.CHARGE_TIME)
      .addProperty(PowerProperty.IS_TOGGLE, true);
   public static final Modifier CONTROLLED_FLIGHT = new ModifierControlledFlight()
      .addSounds()
      .addProperty(PowerProperty.SPEED, 0.1F)
      .addProperty(PowerProperty.BOOST_SPEED, 0.2F)
      .addProperty(PowerProperty.CAN_BOOST, true)
      .addProperty(PowerProperty.CAN_ROLL, false)
      .addProperty(PowerProperty.BARREL_ROLL, BarrelRoll.NULL)
      .addProperty(PowerProperty.DIVE_SPEED_RETENTION, 0.0F)
      .addProperty(PowerProperty.COLLISION, Collision.FLIGHT)
      .addProperty(PowerProperty.KNOCKBACK, 0.4F);
   public static final Modifier COOLDOWN = new ModifierCooldown().addSounds().addProperty(PowerProperty.COOLDOWN);
   public static final Modifier CRYO_CHARGE = new ModifierCryoCharge().addSounds().addProperty(PowerProperty.IS_TOGGLE, false);
   public static final Modifier CRYOBALL = new Modifier()
      .addSounds()
      .addProfile(DamageProfiles.COLD_BALL)
      .addProperty(PowerProperty.RADIUS, 1.0F)
      .addProperty(PowerProperty.COOLDOWN_TIME, 20);
   public static final Modifier DAMAGE_BONUS = new ModifierDamageBonus().addProperty(PowerProperty.DAMAGE_BONUS).addProperty(PowerProperty.AMOUNT);
   public static final Modifier DAMAGE_IMMUNITY = new ModifierImmunity()
      .addSounds()
      .addProperty(PowerProperty.DAMAGE_TYPE)
      .setFormatting(Modifier::damageTypeFormat);
   public static final Modifier DAMAGE_RESISTANCE = new ModifierResistance()
      .addSounds()
      .addProperty(PowerProperty.DAMAGE_TYPE)
      .addProperty(PowerProperty.FACTOR, 0.5F);
   public static final Modifier DAMAGE_WEAKNESS = new ModifierWeakness()
      .addSounds()
      .addProperty(PowerProperty.DAMAGE_TYPE)
      .addProperty(PowerProperty.FACTOR, 2.0F);
   public static final Modifier EARTHQUAKE = new Modifier()
      .addProfile(DamageProfiles.EARTHQUAKE)
      .addProperty(PowerProperty.RADIUS, 20.0F)
      .addProperty(PowerProperty.KNOCKBACK, 1.0F)
      .addProperty(PowerProperty.DURATION, 100)
      .addProperty(PowerProperty.COOLDOWN_TIME, 160);
   public static final Modifier ENERGY_BLAST = new Modifier()
      .addSounds()
      .addProfile(DamageProfiles.ENERGY_BLAST)
      .addProperty(PowerProperty.RANGE, 32.0F)
      .addProperty(PowerProperty.COOLDOWN_TIME, 30);
   public static final Modifier ENERGY_BOLT = new Modifier()
      .addSounds()
      .addProfile(DamageProfiles.LASER_BOLT_SUIT)
      .addProperty(PowerProperty.IS_EXPLOSIVE, true)
      .addProperty(PowerProperty.COOLDOWN_TIME, 15);
   public static final Modifier ENERGY_MANIPULATION = new ModifierEnergyManipulation()
      .addSounds()
      .addProfile(DamageProfiles.ENERGY_DISCHARGE)
      .addProperty(PowerProperty.CHARGE_TIME, 15)
      .addProperty(PowerProperty.RANGE, 48.0F)
      .addProperty(PowerProperty.IS_TOGGLE, false);
   public static final Modifier ENERGY_PROJECTION = new ModifierEnergyProjection()
      .addSounds()
      .addProfile(DamageProfiles.ENERGY_PROJ)
      .addProperty(PowerProperty.RANGE, 10.0F)
      .addProperty(PowerProperty.RADIUS, 0.1F)
      .addProperty(PowerProperty.CAN_DO_GRIEFING, true)
      .addProperty(PowerProperty.IS_TOGGLE, false);
   public static final Modifier EQUIPMENT = new ModifierEquipment().addSounds().addProperty(PowerProperty.EQUIPMENT, EquipmentSet.ALL);
   public static final Modifier ETERNIUM_WEAKNESS = new ModifierEterniumWeakness()
      .addSounds()
      .addProperty(PowerProperty.RADIUS, 3.0F)
      .addProperty(PowerProperty.DURATION, 120);
   public static final Modifier FIREBALL = new Modifier()
      .addSounds()
      .addProfile(DamageProfiles.FIREBALL)
      .addProperty(PowerProperty.RADIUS, 2.5F)
      .addProperty(PowerProperty.COOLDOWN_TIME, 5);
   public static final Modifier FIRE_IMMUNITY = new ModifierFireImmunity();
   public static final Modifier FIRE_RESISTANCE = new ModifierFireResistance().addProperty(PowerProperty.DURATION, Integer.valueOf(60));
   public static final Modifier FIRE_WEAKNESS = new ModifierFireWeakness()
      .addSounds()
      .addProperty(PowerProperty.RADIUS, 2.5F)
      .addProperty(PowerProperty.DURATION, 100);
   public static final Modifier FLAME_BLAST = new ModifierFlameBlast()
      .addProfile(DamageProfiles.FLAME_BLAST)
      .addProperty(PowerProperty.RANGE, 10.0F)
      .addProperty(PowerProperty.CAN_DO_GRIEFING, true);
   public static final Modifier FLIGHT = new ModifierFlight().addSounds().addProperty(PowerProperty.SPEED, 0.1F);
   public static final Modifier FROST_WALKING = new ModifierFrostWalking().addProperty(PowerProperty.RADIUS, Float.valueOf(2.0F));
   public static final Modifier GLIDING = new ModifierGliding()
      .addSounds()
      .addProperty(PowerProperty.GLIDING, Gliding.DEFAULT)
      .addProperty(PowerProperty.IS_POWERED)
      .addProperty(PowerProperty.IS_CONTROLLED)
      .addProperty(PowerProperty.CAN_JUMP_ACTIVATE, true)
      .addProperty(PowerProperty.BOOST_SPEED, 0.1F)
      .addProperty(PowerProperty.COLLISION, Collision.GLIDING)
      .addProperty(PowerProperty.KNOCKBACK, 0.75F);
   public static final Modifier GRAVITY_MANIPULATION = new ModifierGravityManipulation()
      .addSounds()
      .addProperty(PowerProperty.AFFECTS_USER, false)
      .addProperty(PowerProperty.MIN_GRAVITY, 1.0F)
      .addProperty(PowerProperty.MAX_GRAVITY, 2.0F)
      .addProperty(PowerProperty.RANGE, 24.0F)
      .addProperty(PowerProperty.RADIUS, 16.0F)
      .addProperty(PowerProperty.IS_TOGGLE, false);
   public static final Modifier GROUND_SMASH = new Modifier()
      .addProfile(DamageProfiles.GROUND_SMASH)
      .addProperty(PowerProperty.RADIUS, 3.0F)
      .addProperty(PowerProperty.KNOCKBACK, 3.0F)
      .addProperty(PowerProperty.COOLDOWN_TIME, 40)
      .addProperty(PowerProperty.CAN_DO_GRIEFING, true);
   public static final Modifier HEALING_FACTOR = new ModifierHealingFactor().addSounds().addProperty(PowerProperty.DELAY, 80);
   public static final Modifier HEAT_VISION = new ModifierHeatVision()
      .addSounds()
      .addProfile(DamageProfiles.HEAT_VISION)
      .addProperty(PowerProperty.RANGE, 32.0F)
      .addProperty(PowerProperty.RADIUS, 0.0F)
      .addProperty(PowerProperty.CAN_DO_GRIEFING, true)
      .addProperty(PowerProperty.IS_TOGGLE, false);
   public static final Modifier HOVER = new ModifierHover().addSounds().addProperty(PowerProperty.IS_TOGGLE, true);
   public static final Modifier ICICLES = new Modifier()
      .addSounds()
      .addProfile(DamageProfiles.ICICLE)
      .addProperty(PowerProperty.QUANTITY, 5)
      .addProperty(PowerProperty.SPREAD, 0.5F)
      .addProperty(PowerProperty.COOLDOWN_TIME, 5);
   public static final Modifier INTANGIBILITY = new ModifierIntangibility()
      .addSounds()
      .addProperty(PowerProperty.IS_ABSOLUTE)
      .addProperty(PowerProperty.IS_TOGGLE, true);
   public static final Modifier INVISIBILITY = new ModifierInvisibility().addSounds().addProperty(PowerProperty.IS_TOGGLE, true);
   public static final Modifier LEAPING = new Modifier().addSounds().addProperty(PowerProperty.LEAP_AMOUNT, Leaping.DEFAULT);
   public static final Modifier LIGHTNING_CAST = new Modifier()
      .addSounds()
      .addProfile(DamageProfiles.LIGHTNING)
      .addProperty(PowerProperty.RANGE, 48.0F)
      .addProperty(PowerProperty.CHAIN_RADIUS, 2.5F)
      .addProperty(PowerProperty.COOLDOWN_TIME, 20);
   public static final Modifier METAL_SKIN = new ModifierMetalSkin();
   public static final Modifier POTION_IMMUNITY = new ModifierPotionImmunity().addProperty(PowerProperty.POTION_EFFECTS);
   public static final Modifier POTION_RETENTION = new ModifierPotionRetention().addProperty(PowerProperty.POTION_EFFECTS);
   public static final Modifier PROJECTILE_IMMUNITY = new ModifierProjectileImmunity().addSounds();
   public static final Modifier PROPELLED_FLIGHT = new ModifierPropelledFlight().addSounds();
   public static final Modifier REGENERATION = new ModifierRegeneration().addProperty(PowerProperty.FACTOR, Float.valueOf(4.0F));
   public static final Modifier REPULSOR_BLAST = new Modifier()
      .addSounds()
      .addProfile(DamageProfiles.REPULSOR)
      .addProperty(PowerProperty.RANGE, 48.0F)
      .addProperty(PowerProperty.SPEED, 20.0F)
      .addProperty(PowerProperty.SPREAD, 0.0F)
      .addProperty(PowerProperty.RADIUS, 0.0F)
      .addProperty(PowerProperty.COOLDOWN_TIME, 30);
   public static final Modifier SENTRY_MODE = new ModifierSentryMode().addSounds();
   public static final Modifier SHADOWDOME = new ModifierShadowDome()
      .addSounds()
      .addProperty(PowerProperty.CHARGE_TIME, 40)
      .addProperty(PowerProperty.DURATION, 1200)
      .addProperty(PowerProperty.RADIUS, 24.0F);
   public static final Modifier SHADOWFORM = new ModifierShadowForm().addSounds().addProperty(PowerProperty.IS_TOGGLE, true);
   public static final Modifier SHAPE_SHIFTING = new ModifierShapeShifting();
   public static final Modifier SHIELD = new ModifierShield()
      .addSounds()
      .addProperty(PowerProperty.SHIELD, Shield.DEFAULT)
      .addProperty(PowerProperty.COVERAGE, Coverage.DEFAULT)
      .addProperty(PowerProperty.KNOCKBACK, 0.2F)
      .addProperty(PowerProperty.IS_TOGGLE, true);
   public static final Modifier SHIELD_THROWING = new Modifier()
      .addSounds()
      .addProperty(PowerProperty.COOLDOWN_TIME, 40)
      .addProperty(PowerProperty.CAN_DO_GRIEFING, true);
   public static final Modifier SIZE_MANIPULATION = new ModifierSizeManipulation()
      .addSounds()
      .addProperty(PowerProperty.IS_INSTANT, true)
      .addProperty(PowerProperty.MIN_SIZE, 0.5F)
      .addProperty(PowerProperty.MAX_SIZE, 1.0F);
   public static final Modifier SLOW_MOTION = new ModifierSlowMotion().addSounds().addProperty(PowerProperty.IS_TOGGLE, true);
   public static final Modifier SONIC_WAVES = new ModifierSonicWaves()
      .addSounds()
      .addProfile(DamageProfiles.SONIC_WAVES)
      .addProperty(PowerProperty.KNOCKBACK, 0.025F)
      .addProperty(PowerProperty.CAN_BREAK_GLASS, true)
      .addProperty(PowerProperty.IS_TOGGLE, false);
   public static final Modifier SPEED_DISINTEGRATION = new ModifierSpeedDisintegration().addProperty(PowerProperty.FACTOR, Float.valueOf(0.25F));
   public static final Modifier SPELLCASTING = new ModifierSpellcasting().addSounds().addProperty(PowerProperty.SPELLS, SpellSet.ALL);
   public static final Modifier SPIKE_BURST = new Modifier().addSounds().addProfile(DamageProfiles.SPIKE).addProperty(PowerProperty.COOLDOWN_TIME, 5);
   public static final Modifier SUPER_SPEED = new ModifierSuperSpeed()
      .addSounds()
      .addProperty(PowerProperty.CAN_USE_TREADMILL)
      .addProperty(PowerProperty.CAN_USE_TACHYONS, true);
   public static final Modifier TELEKINESIS = new ModifierTelekinesis()
      .addSounds()
      .addProperty(PowerProperty.TELEKINESIS, Telekinesis.ALL)
      .addProperty(PowerProperty.CAN_GRAB, Grabbables.ALL)
      .addProperty(PowerProperty.RANGE, 10.0F);
   public static final Modifier TELEPORTATION = new ModifierTeleportation()
      .addSounds()
      .addProperty(PowerProperty.CAN_REACH_MOON, false)
      .addProperty(PowerProperty.RANGE, 128.0F);
   public static final Modifier TENTACLES = new ModifierTentacles()
      .addSounds()
      .addProperty(PowerProperty.TENTACLES)
      .addProperty(PowerProperty.CLIMBING, Climbing.NULL)
      .addProperty(PowerProperty.TENTACLE_STRIKE, TentacleStrike.NULL)
      .addProfile(DamageProfiles.TENTACLE_JAB)
      .addProperty(PowerProperty.RANGE, 8.0F)
      .addProperty(PowerProperty.CAN_BREAK_GLASS, true);
   public static final Modifier THORNS = new ModifierThorns().addSounds().addProfile(DamageProfiles.THORNS).addProperty(PowerProperty.FACTOR, 0.25F);
   public static final Modifier TRANSFORMATION = new ModifierTransformation()
      .addSounds()
      .addProperty(PowerProperty.KEY, "")
      .addProperty(PowerProperty.TRANSFORMATION)
      .addProperty(PowerProperty.IS_TOGGLE, true);
   public static final Modifier WALL_CRAWLING = new ModifierWallCrawling().addSounds();
   public static final Modifier WATER_BREATHING = new ModifierWaterBreathing();
   public static final Modifier WEB_SWINGING = new ModifierWebSwinging()
      .addSounds()
      .addProperty(PowerProperty.COOLDOWN_TIME, 5)
      .addProperty(PowerProperty.IS_TOGGLE, true);
   public static final Modifier WEB_ZIP = new Modifier().addSounds().addProperty(PowerProperty.RANGE, 48.0F).addProperty(PowerProperty.COOLDOWN_TIME, 20);
   protected static final Random RAND = new Random();
   private final Map<PowerProperty, Object> properties = new HashMap<>();
   private Function<ModifierEntry, List<String>> formatter;
   private ModifierIcon icon;

   public static Modifier getModifierFromName(String key) {
      return REGISTRY.getObject(key);
   }

   public static String getNameForModifier(Modifier value) {
      return REGISTRY.getNameForObject(value);
   }

   public void init(ModifierEntry entry) {
   }

   public <T> Modifier addProperty(PowerProperty<T> property, T defVal) {
      this.properties.put(property, defVal);
      return this;
   }

   public Modifier addProperty(PowerProperty<?> property) {
      return this.addProperty(property, null);
   }

   public Modifier addSounds() {
      return this.addProperty(PowerProperty.SOUND_EVENTS, SoundDispatcher.EMPTY);
   }

   public Modifier addProfile(DamageProfile profile) {
      return this.addProperty(PowerProperty.DAMAGE_PROFILE, profile);
   }

   public Map<PowerProperty, Object> getProperties() {
      return this.properties;
   }

   public Modifier setFormatting(Function<ModifierEntry, List<String>> func) {
      this.formatter = func;
      return this;
   }

   public <T> Modifier setFormatting(String key, PowerProperty<T> property, Function<T, Object> func) {
      return this.setFormatting(e -> Arrays.asList(SHFormatHelper.translateFormatted(key, func.apply(e.get(property)))));
   }

   public Modifier setFormatting(String key, PowerProperty property) {
      return this.setFormatting(key, property, t -> t);
   }

   public String format(ModifierEntry e, String prefix) {
      return this.formatter != null ? prefix + this.formatter.apply(e).stream().collect(Collectors.joining("\n" + prefix)) : null;
   }

   public Modifier setIcon(ModifierIcon icon) {
      this.icon = icon;
      return this;
   }

   public ModifierIcon getIcon() {
      return this.icon;
   }

   public String getUnlocalizedName() {
      return "modifier." + this.getName().replace(':', '.');
   }

   public String getLocalizedName() {
      return Language.getInstance().getOrDefault(this.getUnlocalizedName() + ".name");
   }

   public String getName() {
      return this.delegate.name();
   }

   public boolean isActive(LivingEntity entity) {
      return true;
   }

   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
   }

   public void onRemoved(LivingEntity entity, Hero hero, ModifierEntry entry) {
   }

   public IntConsumer onScrollWheel(Player player, Hero hero, ModifierEntry entry) {
      return null;
   }

   public boolean canTakeDamage(LivingEntity entity, LivingEntity attacker, Hero hero, ModifierEntry entry, DamageSource source, float amount) {
      return true;
   }

   public float damageTaken(
      LivingEntity entity, LivingEntity attacker, Hero hero, ModifierEntry entry, DamageSource source, float amount, float originalAmount
   ) {
      return amount;
   }

   public float damageDealt(
      LivingEntity entity, LivingEntity target, Hero hero, ModifierEntry entry, DamageSource source, float amount, float originalAmount
   ) {
      return amount;
   }

   public float damageReduction(LivingEntity entity, Hero hero, ModifierEntry entry, DamageSource source, float reduction) {
      return reduction;
   }

   public int compareTo(Modifier o) {
      return COMPARATOR.compare(this, o);
   }

   public boolean test(LivingEntity entity, HeroIteration iter) {
      return iter != null && iter.hero.hasEnabledModifier(entity, this);
   }

   protected static List<String> damageTypeFormat(ModifierEntry e) {
      return Arrays.asList(e.get(PowerProperty.DAMAGE_TYPE).getLocalizedName());
   }

   public static void register() {
      REGISTRY.registerAll(Modifier.class, Modifier.class);
   }
}
