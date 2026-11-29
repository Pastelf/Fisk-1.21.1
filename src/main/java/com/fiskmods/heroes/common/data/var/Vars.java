package com.fiskmods.heroes.common.data.var;

import com.fiskmods.heroes.client.animation.AnimationState;
import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.DimensionalCoords;
import com.fiskmods.heroes.common.data.type.CooldownContainer;
import com.fiskmods.heroes.common.data.type.WallCrawling;
import com.fiskmods.heroes.common.hero.Heroes;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.speedster.SpeedsterHelper;
import com.fiskmods.heroes.common.item.weapon.IReloadableWeapon;
import com.fiskmods.heroes.common.item.weapon.IScopeWeapon;
import com.fiskmods.heroes.common.predicate.SHPredicates;
import com.fiskmods.heroes.common.quiver.Quiver;
import com.fiskmods.heroes.util.SHHelper;
import net.neoforged.fml.LogicalSide;
import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

public interface Vars {
   DataVar<List<Integer>> TENTACLES = new DataVarTentacles(null).pred2(Modifier.TENTACLES).save(2).reset(7);
   DataVar<Short> SHIELD_COOLDOWN = new DataVar<>((short)0).save(2).reset(1);
   DataVar<Byte> SPEED = new DataVar<>((byte)4).saveAll().reset(1);
   DataVar<Byte> SPEED_EXPERIENCE_LEVEL = new DataVar<>((byte)0).saveAll();
   DataVar<Integer> SPEED_EXPERIENCE_TOTAL = new DataVar<>(0).saveAll();
   DataVar<Float> SPEED_EXPERIENCE_BAR = new DataVar<>(0.0F).saveAll();
   DataVar<Integer> SPEED_LEVEL_UP_COOLDOWN = new DataVar<>(0).save(2);
   DataVar<Boolean> TREADMILL_DECREASING = new DataVar<>(true).save(2);
   DataVar<Boolean> SPEEDING = new DataVarSoundBool(false, Modifier.SUPER_SPEED).pred(SpeedsterHelper::hasSuperSpeed).saveAll().reset(5);
   DataVar<Boolean> SLOW_MOTION = new DataVarSoundBool(false, Modifier.SLOW_MOTION).pred2(Modifier.SLOW_MOTION.and(Entity::isAlive)).saveAll().reset(7);
   DataVar<Boolean> INTANGIBLE = new DataVarIntangible(false).pred2(Modifier.INTANGIBILITY.and(Entity::isAlive)).saveAll().reset(7);
   DataVar<Boolean> INVISIBLE = new DataVarInvisible(false).pred2(Modifier.INVISIBILITY.and(Entity::isAlive)).saveAll().reset(7);
   DataVar<Boolean> HOVERING = new DataVarSoundBool(false, Modifier.HOVER)
      .pred2(Modifier.HOVER.and(SHPredicates.IS_FLYING.negate().and(t -> !t.onGround())))
      .saveAll()
      .reset(7);
   DataVar<Boolean> SHIELD = new DataVarSoundBool(false, Modifier.SHIELD).pred2(Modifier.SHIELD.and(SHPredicates.EMPTY_HAND)).saveAll().reset(7);
   DataVar<Boolean> BLADE = new DataVarSoundBool(false, Modifier.BLADE).pred2(Modifier.BLADE.and(SHPredicates.EMPTY_HAND)).saveAll().reset(7);
   DataVar<Boolean> PUNCHMODE = new DataVarSoundBool(false, Modifier.CHARGED_PUNCH)
      .pred2(Modifier.CHARGED_PUNCH.and(SHPredicates.EMPTY_HAND))
      .saveAll()
      .reset(7);
   DataVar<Boolean> SHADOWFORM = new DataVarShadowform(false).pred2(Modifier.SHADOWFORM.and(Entity::isAlive)).saveAll().reset(7);
   DataVar<Boolean> MASK_OPEN = new DataVarMaskOpen(false).pred2(SHHelper::hasMaskToggle).saveAll().reset(7);
   DataVar<Boolean> SUIT_OPEN = new DataVar<>(false).pred2(Modifier.SENTRY_MODE).saveAll().reset(7);
   DataVar<Boolean> GLIDING = new DataVarSoundBool(false, Modifier.GLIDING).pred2(Modifier.GLIDING).saveAll().reset(7);
   DataVar<Boolean> TENTACLE_LIFT = new DataVar<>(false).pred2(SHPredicates.TENTACLES_CLIMBING.and(TENTACLES.isValue(null).negate())).save(2).reset(7);
   DataVar<Boolean> WEB_SWINGING = new DataVarSoundBool(false, Modifier.WEB_SWINGING).pred2(Modifier.WEB_SWINGING).saveAll().reset(7);
   DataVar<Boolean> FLYING = new DataVarSoundBool(false, Modifier.CONTROLLED_FLIGHT).pred2(Modifier.CONTROLLED_FLIGHT).saveAll().reset(7);
   DataVar<Boolean> AIMING = new DataVarAiming(false, SoundTrigger.AIMING).pred(Entity::isAlive).save(2).reset(7);
   DataVar<Boolean> HORIZONTAL_BOW = new DataVarSoundBool(false, Modifier.ARCHERY).pred2(Modifier.ARCHERY).save(2).reset(7);
   DataVar<Boolean> SHIELD_BLOCKING = new DataVarSoundBool(false, SoundTrigger.BLOCK, Modifier.SHIELD)
      .pred(SHIELD.isValue(true).and(SHIELD_COOLDOWN.isValue((short)0)))
      .save(2)
      .reset(7);
   DataVar<Boolean> LIGHTSOUT = new DataVarLightsOut(false).pred2(Modifier.SHADOWDOME.and(Entity::isAlive)).save(2).reset(7);
   DataVar<Boolean> CRYO_CHARGING = new DataVarSoundBool(false, new SoundTrigger[]{SoundTrigger.CHARGE, null}, Modifier.CRYO_CHARGE)
      .pred2(Modifier.CRYO_CHARGE)
      .save(2)
      .reset(7);
   DataVar<Boolean> BEAM_CHARGING = new DataVarSoundBool(false, SoundTrigger.BEAM_CHARGE, Modifier.CHARGED_BEAM).pred2(Modifier.CHARGED_BEAM).save(2).reset(7);
   DataVar<Boolean> ENERGY_CHARGING = new DataVarSoundBool(false, new SoundTrigger[]{SoundTrigger.CHARGE, null}, Modifier.ENERGY_MANIPULATION)
      .pred2(Modifier.ENERGY_MANIPULATION)
      .save(2)
      .reset(7);
   DataVar<Boolean> JETPACKING = new DataVar<>(false).pred2(Modifier.PROPELLED_FLIGHT.or(SHPredicates.GLIDING_FLIGHT2)).save(2).reset(7);
   DataVar<Boolean> GLIDE_FLYING = new DataVar<>(false).pred2(SHPredicates.GLIDING_FLIGHT2.and(GLIDING.isValue(true))).save(2).reset(7);
   DataVar<Boolean> TELEKINESIS = new DataVar<>(false).pred2(Modifier.TELEKINESIS).save(2).reset(7);
   DataVar<Boolean> SONIC_WAVES = new DataVarSoundBool(false, SoundTrigger.SHOOTS, Modifier.SONIC_WAVES)
      .pred2(Modifier.SONIC_WAVES.and(Entity::isAlive))
      .save(2)
      .reset(7);
   DataVar<Boolean> HEAT_VISION = new DataVar<>(false)
      .setListener(BeamChangeListener.asBool(Modifier.HEAT_VISION))
      .pred2(Modifier.HEAT_VISION.and(Entity::isAlive))
      .save(2)
      .reset(7);
   DataVar<Boolean> ENERGY_PROJECTION = new DataVar<>(false)
      .setListener(BeamChangeListener.asBool(Modifier.ENERGY_PROJECTION))
      .pred2(Modifier.ENERGY_PROJECTION.and(Entity::isAlive))
      .save(2)
      .reset(7);
   DataVar<Boolean> GRAVITY_MANIP = new DataVarSoundBool(false, Modifier.GRAVITY_MANIPULATION)
      .pred2(Modifier.GRAVITY_MANIPULATION.and(Entity::isAlive))
      .save(2)
      .reset(7);
   DataVar<String> DISGUISE = new DataVar().pred2(Modifier.SHAPE_SHIFTING).saveAll().reset(7);
   DataVar<Float> SHAPE_SHIFT_TIMER = new DataVar<>(0.0F).pred2(Modifier.SHAPE_SHIFTING).save(2).reset(7);
   DataVar<Boolean> SHAPE_SHIFTING = new DataVar<>(false).pred2(Modifier.SHAPE_SHIFTING).save(2).reset(7);
   DataVar<String> SHAPE_SHIFTING_FROM = new DataVar().pred2(Modifier.SHAPE_SHIFTING).save(2).reset(7);
   DataVar<String> SHAPE_SHIFTING_TO = new DataVar().pred2(Modifier.SHAPE_SHIFTING).save(2).reset(7);
   DataVar<Byte> SELECTED_ARROW = new DataVar<>((byte)0).saveAll();
   DataVar<Byte> TONFA_STATE = new DataVar<>((byte)0).save(2);
   DataVar<Boolean> PENETRATE_MARTIAN_INVIS = new DataVar<>(false).saveAll();
   DataVar<Boolean> SUPERHERO_LANDING = new DataVar<>(false).revokePerms();
   DataVar<Boolean> SPODERMEN = new DataVar<>(false).revokePerms(LogicalSide.CLIENT).saveAll();
   DataVar<Boolean> IS_SWING_IN_PROGRESS = new DataVar<>(false).save(2);
   DataVar<Byte> SWING_PROGRESS_INT = new DataVar<>((byte)0).save(2);
   DataVar<DimensionalCoords> QR_ORIGIN = new DataVar<>(DimensionalCoords::new).saveAll();
   DataVar<Float> QR_TIMER = new DataVar<>(0.0F).saveAll().reset(1);
   DataVar<Short> TIME_SINCE_DAMAGED = new DataVarTicksSince().save(2).reset(3);
   DataVar<Short> TICKS_SINCE_SWINGING = new DataVar<>((short)32767).pred2(SHPredicates.WEB_SWINGING_ANY).save(2).reset(5);
   DataVar<Short> TICKS_SINCE_WEBSHOOT = new DataVar<>((short)32767).save(2).reset(3);
   DataVar<Short> TICKS_SINCE_SHIELD_DAMAGED = new DataVarTicksSince().save(2).reset(3);
   DataVar<Short> TICKS_SINCE_GUNSHOT = new DataVar<>((short)32767).save(2).reset(3);
   DataVar<Short> TICKS_SINCE_SPRINTING = new DataVarTicksSince().save(2).reset(3);
   DataVar<Float> CRYO_CHARGE = new DataVar<>(0.0F).pred2(Modifier.CRYO_CHARGE).saveAll().reset(7).revokePerms(LogicalSide.CLIENT);
   DataVar<Byte> UTILITY_BELT_TYPE = new DataVar<>((byte)-1).pred2(Modifier.EQUIPMENT).saveAll().reset(7);
   DataVar<Byte> PREV_UTILITY_BELT_TYPE = new DataVar<>((byte)-1).pred2(Modifier.EQUIPMENT).save(2).reset(7);
   DataVar<Byte> TELEPORT_DELAY = new DataVar<>((byte)0).pred2(Modifier.TELEPORTATION).revokePerms(LogicalSide.CLIENT).save(2).reset(7);
   DataVar<DimensionalCoords> TELEPORT_DEST = new DataVar().pred2(Modifier.TELEPORTATION).revokePerms(LogicalSide.CLIENT).reset(7);
   DataVar<Float> SPELL_FRACTION = new DataVar<>(0.0F).pred2(Modifier.SPELLCASTING).save(2).reset(7);
   DataVar<Boolean> PUNCH_CHARGED = new DataVarSoundBool(false, new SoundTrigger[]{SoundTrigger.CHARGED, null}, Modifier.CHARGED_PUNCH)
      .pred(PUNCHMODE.isValue(true))
      .saveAll()
      .reset(7);
   DataVar<Byte> SIZE_STATE = new DataVarSizeState((byte)0).pred2(Modifier.SIZE_MANIPULATION).save(2).reset(7);
   DataVar<CooldownContainer> ABILITY_COOLDOWNS = new DataVar<>(CooldownContainer.factory()).revokePerms();
   DataVar<Byte> MASK_OPEN_TIMER = new DataVar<>((byte)0).save(2).reset(3);
   DataVar<Byte> SUIT_OPEN_TIMER = new DataVarSuitOpenTimer((byte)0).pred2(Modifier.SENTRY_MODE).save(2).reset(7);
   DataVar<Short> METAL_HEAT_COOLDOWN = new DataVar<>((short)0).saveAll().reset(1);
   DataVar<Integer> GRAB_ID = new DataVarGrabId(-1, SoundTrigger.GRABS, Modifier.TELEKINESIS)
      .pred2(Modifier.TELEKINESIS.and(TELEKINESIS.isValue(true)).or(Modifier.TENTACLES.and(TENTACLES.isValue(null).negate())))
      .save(2)
      .reset(7);
   DataVar<Integer> GRABBED_BY = new DataVar<>(-1).save(2).reset(7);
   DataVar<Float> GRAB_DISTANCE = new DataVar<>(0.0F)
      .pred2(Modifier.TELEKINESIS.and(TELEKINESIS.isValue(true)).or(Modifier.TENTACLES.and(TENTACLES.isValue(null).negate())))
      .save(2)
      .reset(7);
   DataVar<Integer> LIGHTSOUT_ID = new DataVarLightsOutId(-1).pred2(Modifier.SHADOWDOME).save(2).reset(7);
   DataVar<Boolean> TENTACLES_RETRACTING = new DataVarSoundBool(false, new SoundTrigger[]{SoundTrigger.DISABLE, null}, Modifier.TENTACLES)
      .pred2(Modifier.TENTACLES.and(TENTACLES.isValue(null).negate()))
      .save(2)
      .reset(7);
   DataVar<Integer> WEB_ROPE_ID = new DataVarWebRope(-1).pred2(SHPredicates.WEB_SWINGING_ANY).save(2).reset(7);
   DataVar<AnimationState> PLAYER_ANIMATION = new DataVarAnimation().saveAll().reset(3);
   DataVar<Float> GRAVITY_AMOUNT = new DataVar<>(0.0F).pred(GRAVITY_MANIP.isValue(true)).save(2).reset(7);
   DataVar<Float> SHIELD_DAMAGE = new DataVar<>(0.0F).save(2).reset(1);
   DataVar<WallCrawling> WALL_CRAWLING = new DataVarWallCrawling().pred2(Modifier.WALL_CRAWLING).saveAll().reset(7);
   DataVar<Boolean> MOVING = new DataVar<>(false).save(2).reset(1);
   DataVar<Boolean> FLIGHT_DIVING = new DataVar<>(false)
      .pred2(Modifier.CONTROLLED_FLIGHT.and(FLYING.isValue(false).and(t -> !t.onGround() && !t.isShiftKeyDown())))
      .save(2)
      .reset(7);
   DataVar<Boolean> SPEED_SPRINTING = new DataVar<>(false).pred(SPEEDING.isValue(true).and(MOVING.isValue(true))).save(2).reset(7);
   DataVar<Byte> AIM_SPRINT_COOLDOWN = new DataVar<>((byte)0).save(2).reset(7);
   DataVar<Boolean> SCOPING = new DataVar<>(false).pred(SHPredicates.entityPred(t -> IScopeWeapon.hasScope(t.getMainHandItem()))).save(2).reset(7);
   DataVar<Quiver> EQUIPPED_QUIVER = new DataVar().save(2);
   DataVar<Byte> EQUIPPED_QUIVER_SLOT = new DataVar<>((byte)-1).save(2);
   DataVar<Byte> EQUIPPED_TACHYON_DEVICE_SLOT = new DataVar<>((byte)-1).save(2);
   DataVar<Boolean> TACHYON_DEVICE_ON = new DataVar<>(false).save(2);
   DataVar<ItemStack> CURRENT_ARROW = new DataVar().save(2);
   DataVar<Byte> FLIGHT_ANIMATION = new DataVar<>((byte)0).pred2(Modifier.PROPELLED_FLIGHT).save(2).reset(7);
   DataVar<Byte> EQUIPPED_AMMO_BAG = new DataVar<>((byte)-1).save(2);
   DataVar<Boolean> PREV_ON_GROUND = new DataVar<>(false).save(2);
   DataVar<Integer> PREV_WEAPON_COOLDOWN = new DataVar<>(0).saveAll();
   DataVarInterp<Double> HEAT_VISION_LENGTH = new DataVarInterp<>(0.0).save(2).reset(7);
   DataVarInterp<Float> AIMED_TIMER = new DataVarInterp<>(0.0F).save(2).reset(3);
   DataVarInterp<Float> AIMING_TIMER = new DataVarInterp<>(0.0F).save(2).reset(3);
   DataVarInterp<Float> BEAM_CHARGE = new DataVarInterp<>(0.0F).pred2(Modifier.CHARGED_BEAM).save(2).reset(7);
   DataVarInterp<Float> BEAM_SHOOTING = new DataVarInterp<>(0.0F)
      .setListener(BeamChangeListener.asFloat(SoundTrigger.SHOOT_ONLY, Modifier.CHARGED_BEAM))
      .pred2(Modifier.CHARGED_BEAM.and(BEAM_CHARGING.isValue(true).and(BEAM_CHARGE.isValue(Float.valueOf(1.0F)))))
      .save(2)
      .reset(7);
   DataVarInterp<Float> BEAM_SHOOTING_TIMER = new DataVarInterp<>(0.0F).save(2).reset(3);
   DataVarInterp<Float> BLADE_TIMER = new DataVarInterp<>(0.0F).save(2).reset(3);
   DataVarInterp<Float> ENERGY_CHARGE = new DataVarInterp<>(0.0F).pred2(Modifier.ENERGY_MANIPULATION).save(2).reset(7).revokePerms(LogicalSide.CLIENT);
   DataVarInterp<Float> ENERGY_PROJECTION_TIMER = new DataVarInterp<>(0.0F).save(2).reset(3);
   DataVarInterp<Float> GLIDING_TIMER = new DataVarInterp<>(0.0F).save(2).reset(3);
   DataVarInterp<Float> GUN_SHOOTING_TIMER = new DataVarInterp<>(0.0F).save(2).reset(3);
   DataVarInterp<Float> HAT_TIP = new DataVarInterp<>(0.0F)
      .pred2((e, h) -> h != null && h.hero == Heroes.senor_cactus)
      .save(2)
      .reset(7)
      .revokePerms(LogicalSide.CLIENT);
   DataVarInterp<Float> HEAT_VISION_TIMER = new DataVarInterp<>(0.0F).save(2).reset(3);
   DataVarInterp<Float> HORIZONTAL_BOW_TIMER = new DataVarInterp<>(0.0F).save(2).reset(3);
   DataVarInterp<Float> INTANGIBILITY_TIMER = new DataVarInterp<>(0.0F).pred2(Modifier.INTANGIBILITY).save(2).reset(7);
   DataVarInterp<Float> INVISIBILITY_TIMER = new DataVarInterp<>(0.0F).pred2(Modifier.INVISIBILITY).save(2).reset(7);
   DataVarInterp<Float> JETPACKING_TIMER = new DataVarSoundFloatToggle(0.0F, SoundTrigger.BOOSTS, Modifier.PROPELLED_FLIGHT, Modifier.GLIDING).save(2).reset(3);
   DataVarInterp<Float> LIGHTSOUT_TIMER = new DataVarInterp<>(0.0F).save(2).reset(3);
   DataVarInterp<Float> MASK_OPEN_TIMER2 = new DataVarInterp<>(0.0F).save(2).reset(3);
   DataVarInterp<Float> METAL_HEAT = new DataVarInterp<>(0.0F).save(2).reset(3);
   DataVarInterp<Float> PUNCHMODE_TIMER = new DataVarInterp<>(0.0F).pred2(Modifier.CHARGED_PUNCH).save(2).reset(7);
   DataVarInterp<Float> PUNCH_CHARGE = new DataVarSoundFloat(0.0F, SoundTrigger.CHARGE, Modifier.CHARGED_PUNCH).pred2(Modifier.CHARGED_PUNCH).save(2).reset(7);
   DataVarInterp<Float> RECOIL = new DataVarInterp<>(0.0F).save(2).reset(3);
   DataVarInterp<Float> RELOAD_TIMER = new DataVarInterp<>(0.0F).pred(SHPredicates.isHolding(IReloadableWeapon.class)).save(2).reset(1);
   DataVarInterp<Float> SCALE = new DataVarInterp<>(1.0F).save(2).reset(3).revokePerms(LogicalSide.CLIENT);
   DataVarInterp<Float> SCOPE_TIMER = new DataVarScopeTimer(0.0F).save(2).reset(3);
   DataVarInterp<Float> SHADOWFORM_TIMER = new DataVarInterp<>(0.0F).pred2(Modifier.SHADOWFORM).save(2).reset(7);
   DataVarInterp<Float> SHIELD_BLOCKING_TIMER = new DataVarInterp<>(0.0F).save(2).reset(3);
   DataVarInterp<Float> SHIELD_TIMER = new DataVarInterp<>(0.0F).save(2).reset(3);
   DataVarInterp<Float> SPELLCAST_TIMER = new DataVarInterp<>(0.0F).pred2(Modifier.SPELLCASTING).reset(7);
   DataVarInterp<Float> SWING_PROGRESS = new DataVarInterp<>(0.0F).save(2);
   DataVarInterp<Float> TACHYON_CHARGE = new DataVarInterp<>(0.0F).save(2);
   DataVarInterp<Float> TELEPORT_TIMER = new DataVarInterp<>(0.0F).pred2(Modifier.TELEPORTATION).save(2).reset(7);
   DataVarInterp<Float> TENTACLE_EXTEND_TIMER = new DataVarTentacleExtend(0.0F)
      .pred2(Modifier.TENTACLES.and(TENTACLES.isValue(null).negate()))
      .save(2)
      .reset(7);
   DataVarInterp<Float> TREADMILL_LIMB_FACTOR = new DataVarInterp<>(0.0F).save(2);
   DataVarInterp<Float> TREADMILL_LIMB_PROGRESS = new DataVarInterp<>(0.0F).save(2);
   DataVarInterp<Float> VEL9_CONVERT = new DataVarInterp<>(0.0F).save(2);
   DataVarInterp<Float> WEAPON_ANIMATION_SPIN_TIMER = new DataVarWeaponSpin(0.0F).reset(1);
   DataVarInterp<Float> WEAPON_ANIMATION_TIMER = new DataVarInterp<>(0.0F).reset(5); // STUB(port): .pred(Activation.HAS_ANIM) é do FiskTag
   DataVarInterp<Float> WEB_AIM_LEFT_TIMER = new DataVarInterp<>(0.0F).reset(3);
   DataVarInterp<Float> WEB_AIM_RIGHT_TIMER = new DataVarInterp<>(0.0F).reset(3);
   DataVarInterp<Float> WEB_RAPPEL_TIMER = new DataVarInterp<>(0.0F).pred2(Modifier.WEB_SWINGING).save(2).reset(7);
   DataVarInterp<Float> WEB_SWINGING_TIMER = new DataVarWebSwingTimer(0.0F).pred2(Modifier.WEB_SWINGING).save(2).reset(7);
   DataVarInterp<Float> WING_ANIMATION_TIMER = new DataVarInterp<>(0.0F).save(2).reset(3);
   DataVarInterp<Float> FLIGHT_TIMER = new DataVarInterp<>(0.0F).pred2(Modifier.CONTROLLED_FLIGHT).save(2).reset(7);
   DataVarInterp<Float> FLIGHT_BOOST_TIMER = new DataVarSoundFloatToggle(0.0F, SoundTrigger.BOOSTS, Modifier.CONTROLLED_FLIGHT)
      .pred2(Modifier.CONTROLLED_FLIGHT)
      .save(2)
      .reset(7);
   DataVarInterp<Float> BARREL_ROLL_TIMER = new DataVarBarrelRoll(0.0F).pred2(Modifier.CONTROLLED_FLIGHT).reset(7);
   DataVarInterp<Float> LEVITATE_TIMER = new DataVarLevitate(0.0F).reset(3);
}
