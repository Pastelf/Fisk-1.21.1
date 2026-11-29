package com.fiskmods.heroes.pack.accessor.entity;

import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.mapper.Accessor;
import com.fiskmods.heroes.pack.JSHero;
import com.fiskmods.heroes.pack.accessor.JSItem;
import com.fiskmods.heroes.pack.accessor.JSTeam;
import com.fiskmods.heroes.pack.accessor.JSVector2;
import com.fiskmods.heroes.pack.accessor.JSVector3;
import com.fiskmods.heroes.pack.accessor.JSWorld;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

@Accessor
public class JSEntity {
   public static final JSEntity NULL = new JSEntity();

   public static JSEntity wrap(Entity entity) {
      return entity instanceof LivingEntity ? JSEntityLiving.wrap((LivingEntity)entity) : JSEntityGeneric.wrap(entity);
   }

   @Accessor.Desc("Checks if this entity is actually a real entity that exists in the world.")
   public boolean exists() {
      return false;
   }

   @Accessor.Desc("Gets the accessor type associated with this entity.")
   public String type() {
      return AccessorType.ENTITY.name();
   }

   @Accessor.ParamNames({"type"})
   @Accessor.ParamDescs({"The accessor type to check for"})
   @Accessor.Desc("Checks if this entity is of the specified type.")
   public boolean is(String type) {
      return AccessorType.ENTITY.matches(type);
   }

   @Accessor.ParamNames({"type"})
   @Accessor.ParamDescs({"The accessor type to cast to"})
   @Accessor.Desc("Gets this entity as an object of the specified type.")
   public JSEntity as(String type) {
      return AccessorType.ENTITY.matches(type) ? this : AccessorType.get(type).as(null);
   }

   @Accessor.Desc("Gets the world object containing this entity.")
   public JSWorld world() {
      return JSWorld.NULL;
   }

   @Accessor.ParamNames({"slot"})
   @Accessor.ParamDescs({"The slot to check. 0=held item, 1-4=armor"})
   @Accessor.Desc("Gets the item currently equipped in the given slot.")
   public JSItem getEquipmentInSlot(int slot) {
      return JSItem.EMPTY;
   }

   @Accessor.Desc("Equivalent to getEquipmentInSlot(4)")
   public final JSItem getWornHelmet() {
      return this.getEquipmentInSlot(4);
   }

   @Accessor.Desc("Equivalent to getEquipmentInSlot(3)")
   public final JSItem getWornChestplate() {
      return this.getEquipmentInSlot(3);
   }

   @Accessor.Desc("Equivalent to getEquipmentInSlot(2)")
   public final JSItem getWornLeggings() {
      return this.getEquipmentInSlot(2);
   }

   @Accessor.Desc("Equivalent to getEquipmentInSlot(1)")
   public final JSItem getWornBoots() {
      return this.getEquipmentInSlot(1);
   }

   @Accessor.Desc("Gets the item currently held in this entity's hand.")
   public JSItem getHeldItem() {
      return JSItem.EMPTY;
   }

   @Accessor.ParamNames({"id"})
   @Accessor.ParamDescs({"The numerical potion id of the effect that is being checked for"})
   @Accessor.Desc("Checks if this entity currently has the specified potion effect applied on them.")
   public boolean hasPotionEffect(int id) {
      return false;
   }

   @Accessor.ParamNames({"key"})
   @Accessor.ParamDescs({"The namespaced id of the effect that is being checked for (e.g., \"fiskheroes:velocity_nine\")"})
   @Accessor.Desc("Checks if this entity currently has the specified FiskHeroes status effect applied on them.")
   public boolean hasStatusEffect(String key) {
      return false;
   }

   @Accessor.Desc("Gets the current health of this entity, in half-hearts.")
   public double getHealth() {
      return 0.0;
   }

   @Accessor.Desc("Gets the current maximum health of this entity, in half-hearts.")
   public double getMaxHealth() {
      return 0.0;
   }

   @Accessor.Desc("Gets the current amount of absorption on this entity, in half-hearts.")
   public double getAbsorptionAmount() {
      return 0.0;
   }

   @Accessor.Desc("Gets the remaining air supply of this entity before drowning, in ticks.")
   public int getAir() {
      return 0;
   }

   @Accessor.Desc("Checks if this entity is a child.")
   public boolean isChild() {
      return false;
   }

   @Accessor.Desc("Checks if this entity is currently crouching.")
   public boolean isSneaking() {
      return false;
   }

   @Accessor.Desc("Checks if this entity is currently sprinting.")
   public boolean isSprinting() {
      return false;
   }

   @Accessor.Desc("Checks if this entity is currently on fire.")
   public boolean isBurning() {
      return false;
   }

   @Accessor.Desc("Checks if this entity is currently standing on solid ground.")
   public boolean isOnGround() {
      return false;
   }

   @Accessor.Desc("Checks if this entity is currently alive.")
   public boolean isAlive() {
      return false;
   }

   @Accessor.Desc("Checks if this entity is invulnerable, i.e. they can't take any damage.")
   public boolean isInvulnerable() {
      return false;
   }

   @Accessor.Desc("Checks if this entity is currently standing in a block of water.")
   public boolean isInWater() {
      return false;
   }

   @Accessor.Desc("Checks if this entity is either currently standing in a block of water, or is exposed to rain.")
   public boolean isWet() {
      return false;
   }

   @Accessor.Desc("Checks if this entity's arm swing animation is currently in progress.")
   public boolean isPunching() {
      return false;
   }

   @Accessor.Desc("Checks if this entity is currently wearing a full set of some superhero suit.")
   public boolean isWearingFullSuit() {
      return false;
   }

   @Accessor.Desc("Checks if this entity is a living entity, i.e. a mob or a player.")
   public boolean isLivingEntity() {
      return false;
   }

   @Deprecated
   @Accessor.Desc("Checks if this entity is a display stand or suit preview in the Suit Database. See also: as(\"DISPLAY\")")
   public boolean isDisplayStand() {
      return false;
   }

   @Deprecated
   @Accessor.Desc("Checks if this entity is a suit preview in the Metahuman Log. See also: as(\"DISPLAY\")")
   public boolean isBookPlayer() {
      return false;
   }

   @Deprecated
   @Accessor.Desc("Checks if this entity is a player. Equivalent to is(\"PLAYER\")")
   public boolean isPlayer() {
      return false;
   }

   @Deprecated
   @Accessor.Desc("Gets this entity as a player object. Equivalent to as(\"PLAYER\")")
   public JSPlayer asPlayer() {
      return JSPlayer.NULL;
   }

   @Accessor.Desc("Checks if this entity is classified as an arthropod, i.e. a spider, silverfish, creetle, etc.")
   public boolean isArthropod() {
      return false;
   }

   @Accessor.Desc("Checks if this entity is classified as an undead, i.e. a skeleton, zombie, pigman, etc.")
   public boolean isUndead() {
      return false;
   }

   @Accessor.ParamNames({"other"})
   @Accessor.ParamDescs({"The other entity"})
   @Accessor.Desc("Checks if this entity has a clear line of sight to the other specified entity")
   public boolean canSee(JSEntity other) {
      return false;
   }

   @Accessor.Desc("Gets the name of this entity. If this entity is a player, their username will be returned.")
   public String getName() {
      return "null";
   }

   @Accessor.Desc("Gets the UUID of this entity.")
   public String getUUID() {
      return "null";
   }

   @Accessor.Desc("Gets the registered name associated with this entity type.")
   public String getEntityName() {
      return "null";
   }

   @Accessor.Desc("Gets the amount of ticks (i.e. 1/20ths of a second) that this entity has existed in its current world. Note that this is NOT equivalent to the total world playtime for a player.")
   public int ticksExisted() {
      return 0;
   }

   @Accessor.Desc("Gets the x-coordinate of where this entity is in the world.")
   public double posX() {
      return 0.0;
   }

   @Accessor.Desc("Gets the y-coordinate of where this entity is in the world.")
   public double posY() {
      return 0.0;
   }

   @Accessor.Desc("Gets the z-coordinate of where this entity is in the world.")
   public double posZ() {
      return 0.0;
   }

   @Accessor.Desc("Gets the eye height of this entity (i.e. the distance between its feet and eyes) in blocks.")
   public double eyeHeight() {
      return 0.0;
   }

   @Accessor.Desc("Gets the position of this entity in the world, represented by a vector.")
   public JSVector3 pos() {
      return JSVector3.ZERO;
   }

   @Accessor.Desc("Gets the position of this entity's eyes in the world, represented by a vector.")
   public JSVector3 eyePos() {
      return JSVector3.ZERO;
   }

   @Accessor.Desc("Gets the x-component of this entity's current velocity in the world.")
   public double motionX() {
      return 0.0;
   }

   @Accessor.Desc("Gets the y-component of this entity's current velocity in the world.")
   public double motionY() {
      return 0.0;
   }

   @Accessor.Desc("Gets the x-component of this entity's current velocity in the world.")
   public double motionZ() {
      return 0.0;
   }

   @Accessor.Desc("Gets this entity's current velocity in the world, represented by a vector.")
   public JSVector3 motion() {
      return JSVector3.ZERO;
   }

   @Accessor.Desc("Gets this entity's current velocity in the world, represented by a vector, using interpolation to smooth out decimal values. Use only for rendering.")
   public JSVector3 motionInterpolated() {
      return JSVector3.ZERO;
   }

   @Accessor.Desc("Gets the pitch rotation of this entity in degrees.")
   public double rotPitch() {
      return 0.0;
   }

   @Accessor.Desc("Gets the yaw rotation of this entity's head in degrees.")
   public double rotYaw() {
      return 0.0;
   }

   @Accessor.Desc("Gets the yaw rotation of this entity's body in degrees.")
   public double rotBodyYaw() {
      return 0.0;
   }

   @Accessor.Desc("Gets the yaw rotation of this entity's body in degrees, using interpolation to smooth out decimal values. Use only for rendering..")
   public double rotBodyYawInterpolated() {
      return 0.0;
   }

   @Accessor.Desc("Gets this entity's current rotation in degrees, represented by a vector where x=pitch and y=yaw.")
   public JSVector2 rotation() {
      return JSVector2.ZERO;
   }

   @Accessor.Desc("Gets this entity's current rotation in degrees, represented by a vector where x=pitch and y=yaw, using interpolation to smooth out decimal values. Use only for rendering.")
   public JSVector2 rotationInterpolated() {
      return JSVector2.ZERO;
   }

   @Accessor.Desc("Gets the direction of this entity's current rotation, represented as a vector.")
   public JSVector3 getLookVector() {
      return JSVector3.ZERO;
   }

   @Accessor.Desc("Gets the timer for this entity's arm swing animation.")
   public double getPunchTimer() {
      return 0.0;
   }

   @Accessor.Desc("Gets the timer for this entity's arm swing animation, using interpolation to smooth out decimal values. Use only for rendering.")
   public double getPunchTimerInterpolated() {
      return 0.0;
   }

   @Accessor.ParamNames({"key"})
   @Accessor.ParamDescs({"The namespaced id of the data variable for which the value is being retrieved"})
   @Accessor.Desc("Retrieves for this entity the current value associated with the specified data variable.")
   public Object getData(String key) {
      return DataVar.getDefaultDataValue(key);
   }

   @Accessor.ParamNames({"key"})
   @Accessor.ParamDescs({"The namespaced id of the data variable for which the value is being retrieved"})
   @Accessor.Desc("Retrieves for this entity the current value associated with the specified data variable, using interpolation to smooth out decimal values. Use only for rendering.")
   public Object getInterpolatedData(String key) {
      return DataVar.getDefaultDataValue(key);
   }

   @Accessor.ParamNames({"key", "default"})
   @Accessor.ParamDescs({"The namespaced id of the data variable for which the value is being retrieved", "The default value to be returned if the specified data variable does not exist"})
   @Accessor.Desc("Retrieves for this entity the current value associated with the specified data variable, or the specified default value if the data variable doesn't exist.")
   public Object getDataOrDefault(String key, Object defVal) {
      try {
         return this.getData(key);
      } catch (IllegalArgumentException var4) {
         return defVal;
      }
   }

   @Accessor.ParamNames({"key", "default"})
   @Accessor.ParamDescs({"The namespaced id of the data variable for which the value is being retrieved", "The default value to be returned if the specified data variable does not exist"})
   @Accessor.Desc("Retrieves for this entity the current value associated with the specified data variable, or the specified default value if the data variable doesn't exist, using interpolation to smooth out decimal values. Use only for rendering.")
   public Object getInterpolatedDataOrDefault(String key, Object defVal) {
      try {
         return this.getInterpolatedData(key);
      } catch (IllegalArgumentException var4) {
         return defVal;
      }
   }

   @Accessor.ParamNames({"ticks"})
   @Accessor.ParamDescs({"The amount of ticks that each cycle of the loop will last for"})
   @Accessor.Desc("Gets a number which cycles between 0-1 over time. Use only for rendering.")
   public double loop(double ticks) {
      return 0.0;
   }

   @Accessor.ParamNames({"sound", "volume", "pitch"})
   @Accessor.ParamDescs({"The namespaced sound id of the sound effect to be played", "The volume at which the sound should be played", "The pitch at which the sound should be played"})
   public void playSound(String sound, double volume, double pitch) {
   }

   @Accessor.Desc("Gets the team that this entity is on, if any.")
   public JSTeam team() {
      return JSTeam.NULL;
   }

   @Accessor.ParamNames({"hero", "damageProfile", "deathMessage", "amount"})
   @Accessor.ParamDescs({"The hero to pull the damage profile reference from", "The name of the damage profile to use", "The death message to use. %1$s references the entity that got damaged", "The amount of damage to deal, in half-hearts"})
   @Accessor.Desc("Attempts to damage this entity with the specified damage profile by the given amount.")
   public void hurt(JSHero hero, String damageProfile, String deathMessage, float amount) {
   }

   @Accessor.ParamNames({"hero", "damageProfile", "deathMessage", "amount", "attacker"})
   @Accessor.ParamDescs({"The hero to pull the damage profile reference from", "The name of the damage profile to use", "The death message to use. %2$s references the attacker, while %1$s references the entity that got damaged", "The amount of damage to deal, in half-hearts", "The attacker entity, the source of the damage"})
   @Accessor.Desc("Attempts to damage this entity with the specified damage profile by the given amount, as if it were done by the specified attacker entity.")
   public void hurtByAttacker(JSHero hero, String damageProfile, String deathMessage, float amount, JSEntity attacker) {
   }
}
