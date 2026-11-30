package com.fiskmods.heroes.pack.accessor.entity;

import com.fiskmods.heroes.common.damage.CustomDamageSourceSH;
import com.fiskmods.heroes.common.damage.CustomEntityDamageSourceSH;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.pack.HeroPackHeroLoader;

import net.minecraft.tags.EntityTypeTags;
import com.fiskmods.heroes.common.data.effect.EffectRegistry;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.common.data.var.DataVarInterp;
import com.fiskmods.heroes.common.entity.player.DisplayEntity;
import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.pack.HeroPackHeroLoader;
import com.fiskmods.heroes.pack.JSHero;
import com.fiskmods.heroes.pack.accessor.JSItem;
import com.fiskmods.heroes.pack.accessor.JSTeam;
import com.fiskmods.heroes.pack.accessor.JSVector2;
import com.fiskmods.heroes.pack.accessor.JSVector3;
import com.fiskmods.heroes.pack.accessor.JSWorld;
import com.fiskmods.heroes.util.SHClientUtils;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.LogicalSide;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.util.Mth;

public class JSEntityLiving extends JSEntity {
   protected final LivingEntity entity;

   protected JSEntityLiving(LivingEntity entity) {
      this.entity = entity;
   }

   public static JSEntity wrap(LivingEntity entity) {
      return (JSEntity)(entity != null ? new JSEntityLiving(entity) : NULL);
   }

   @Override
   public boolean exists() {
      return true;
   }

   @Override
   public String type() {
      return AccessorType.LIVING.name();
   }

   @Override
   public boolean is(String type) {
      return super.is(type) || AccessorType.LIVING.matches(type) || AccessorType.get(type).is(this.entity);
   }

   @Override
   public JSEntity as(String type) {
      return (JSEntity)(!super.is(type) && !AccessorType.LIVING.matches(type) ? AccessorType.get(type).as(this.entity) : this);
   }

   @Override
   public JSWorld world() {
      return JSWorld.wrap(this.entity.level());
   }

   @Override
   public JSItem getEquipmentInSlot(int slot) {
      return JSItem.wrap(FiskServerUtils.getEquipmentInSlot(this.entity, slot));
   }

   @Override
   public JSItem getHeldItem() {
      return JSItem.wrap(this.entity.getMainHandItem());
   }

   @Override
   public boolean hasPotionEffect(int id) {
      // Port: o id numérico é o da 1.7.10 (EffectRegistry.getLegacy).
      Holder<MobEffect> effect = EffectRegistry.getLegacy(id);
      return effect != null && this.entity.hasEffect(effect);
   }

   @Override
   public boolean hasStatusEffect(String key) {
      return StatusEffect.has(this.entity, StatEffect.getEffectFromName(key));
   }

   @Override
   public double getHealth() {
      return (double)this.entity.getHealth();
   }

   @Override
   public double getMaxHealth() {
      return (double)this.entity.getMaxHealth();
   }

   @Override
   public double getAbsorptionAmount() {
      return (double)this.entity.getAbsorptionAmount();
   }

   @Override
   public int getAir() {
      return this.entity.getAirSupply();
   }

   @Override
   public boolean isChild() {
      return this.entity.isBaby();
   }

   @Override
   public boolean isSneaking() {
      return this.entity.isShiftKeyDown();
   }

   @Override
   public boolean isSprinting() {
      return this.entity.isSprinting();
   }

   @Override
   public boolean isBurning() {
      return this.entity.isOnFire();
   }

   @Override
   public boolean isOnGround() {
      return this.entity.onGround();
   }

   @Override
   public boolean isAlive() {
      return this.entity.isAlive();
   }

   @Override
   public boolean isInvulnerable() {
      return this.entity.isInvulnerable();
      // STUB(port): a parte do FiskTag (cooldown de dano na partida) fica de fora com o FiskTag.
   }

   @Override
   public boolean isInWater() {
      return this.entity.isInWater();
   }

   @Override
   public boolean isWet() {
      return this.entity.isInWaterRainOrBubble();
   }

   @Override
   public boolean isPunching() {
      return this.entity.swinging;
   }

   @Override
   public boolean isWearingFullSuit() {
      return HeroTracker.iter(this.entity) != null;
   }

   @Override
   public boolean isLivingEntity() {
      return true;
   }

   @Override
   public boolean isDisplayStand() {
      return DisplayEntity.isStatic(this.entity);
   }

   @Override
   public boolean isBookPlayer() {
      return FMLEnvironment.dist.isClient() && this.isBookPlayerClient();
   }
   private boolean isBookPlayerClient() {
      // Port: era instanceof EntityBookPlayer, o único DisplayEntity do tipo BOOK_PREVIEW.
      return DisplayEntity.get(this.entity).orElse(null) == DisplayEntity.Type.BOOK_PREVIEW;
   }

   @Override
   public boolean isPlayer() {
      return this.entity instanceof Player;
   }

   @Override
   public JSPlayer asPlayer() {
      return JSPlayer.wrapPlayer(this.entity);
   }

   @Override
   public boolean isArthropod() {
      // Port: o EnumCreatureAttribute virou tag de tipo de entidade.
      return this.entity.getType().is(EntityTypeTags.ARTHROPOD);
   }

   @Override
   public boolean isUndead() {
      return this.entity.getType().is(EntityTypeTags.UNDEAD);
   }

   @Override
   public boolean canSee(JSEntity other) {
      Entity e = AccessorType.getEntity(other);
      return e != null && this.entity.hasLineOfSight(e);
   }

   @Override
   public String getName() {
      return this.entity.getName().getString();
   }

   @Override
   public String getUUID() {
      return this.entity.getUUID().toString();
   }

   @Override
   public String getEntityName() {
      return FiskServerUtils.getEntityName(this.entity);
   }

   @Override
   public int ticksExisted() {
      return this.entity.tickCount;
   }

   @Override
   public double posX() {
      return this.entity.getX();
   }

   @Override
   public double posY() {
      return this.entity.getBoundingBox().minY;
   }

   @Override
   public double posZ() {
      return this.entity.getZ();
   }

   @Override
   public double eyeHeight() {
      return (double)this.entity.getEyeHeight();
   }

   @Override
   public JSVector3 pos() {
      return JSVector3.wrap(this.posX(), this.posY(), this.posZ());
   }

   @Override
   public JSVector3 eyePos() {
      return JSVector3.wrap(this.entity.getX(), this.entity.getY() + (double)this.entity.getEyeHeight(), this.entity.getZ());
   }

   @Override
   public double motionX() {
      return this.entity.getX() - this.entity.xo;
   }

   @Override
   public double motionY() {
      return this.entity.getY() - this.entity.yo;
   }

   @Override
   public double motionZ() {
      return this.entity.getZ() - this.entity.zo;
   }

   @Override
   public JSVector3 motion() {
      return JSVector3.wrap(this.motionX(), this.motionY(), this.motionZ());
   }

   @Override
   public JSVector3 motionInterpolated() {
      return FMLEnvironment.dist.isClient() ? this.motionInterpolatedClient() : this.motion();
   }
   private JSVector3 motionInterpolatedClient() {
      return JSVector3.wrap(SHClientUtils.getMotion(this.entity));
   }

   @Override
   public double rotPitch() {
      return (double)this.entity.getXRot();
   }

   @Override
   public double rotYaw() {
      return (double)this.entity.getYRot();
   }

   @Override
   public double rotBodyYaw() {
      return (double)this.entity.yBodyRot;
   }

   @Override
   public double rotBodyYawInterpolated() {
      return FMLEnvironment.dist.isClient() ? this.rotBodyYawInterpolatedClient() : this.rotBodyYaw();
   }
   private double rotBodyYawInterpolatedClient() {
      return (double)SHRenderHelper.interpolate(this.entity.yBodyRot, this.entity.yBodyRotO);
   }

   @Override
   public JSVector2 rotation() {
      return JSVector2.wrap(this.rotPitch(), this.rotYaw());
   }

   @Override
   public JSVector2 rotationInterpolated() {
      return FMLEnvironment.dist.isClient() ? this.rotationInterpolatedClient() : this.rotation();
   }
   private JSVector2 rotationInterpolatedClient() {
      return JSVector2.wrap(
         (double)SHRenderHelper.interpolate(this.entity.getYRot(), this.entity.yRotO),
         (double)SHRenderHelper.interpolate(this.entity.getXRot(), this.entity.xRotO)
      );
   }

   @Override
   public JSVector3 getLookVector() {
      float f1 = Mth.cos(-this.entity.getYRot() * (float) (Math.PI / 180.0) - (float) Math.PI);
      float f2 = Mth.sin(-this.entity.getYRot() * (float) (Math.PI / 180.0) - (float) Math.PI);
      float f3 = -Mth.cos(-this.entity.getXRot() * (float) (Math.PI / 180.0));
      float f4 = Mth.sin(-this.entity.getXRot() * (float) (Math.PI / 180.0));
      return JSVector3.wrap((double)(f2 * f3), (double)f4, (double)(f1 * f3));
   }

   @Override
   public double getPunchTimer() {
      float f1 = this.entity.attackAnim - this.entity.oAttackAnim;
      if (f1 < 0.0F) {
         f1++;
      }

      return (double)(this.entity.oAttackAnim + f1);
   }

   @Override
   public double getPunchTimerInterpolated() {
      return FMLEnvironment.dist.isClient() ? this.getPunchTimerInterpolatedClient() : this.getPunchTimer();
   }
   private double getPunchTimerInterpolatedClient() {
      return (double)this.entity.getAttackAnim(FiskHeroes.proxy.getRenderTick());
   }

   @Override
   public Object getData(String key) {
      return DataVar.getJSWrappedDataValue(key, this.entity, d -> d.get(this.entity));
   }

   @Override
   public Object getInterpolatedData(String key) {
      return DataVar.getJSWrappedDataValue(key, this.entity, d -> d instanceof DataVarInterp ? ((DataVarInterp)d).interpolate(this.entity) : d.get(this.entity));
   }

   @Override
   public double loop(double ticks) {
      return FMLEnvironment.dist.isClient() ? this.loopClient(ticks) : 0.0;
   }
   private double loopClient(double ticks) {
      return (double)((float)this.entity.tickCount + FiskHeroes.proxy.getRenderTick()) / ticks % 1.0;
   }

   @Override
   public void playSound(String sound, double volume, double pitch) {
      SoundEvent event = FiskServerUtils.getSoundEvent(sound);
      if (event != null) {
         this.entity.playSound(event, (float)volume, (float)pitch);
      }
   }

   @Override
   public JSTeam team() {
      return JSTeam.wrap(this.entity.getTeam());
   }

   @Override
   public void hurt(JSHero hero, String damageProfile, String deathMessage, float amount) {
      DamageProfile profile = HeroPackHeroLoader.getDamageProfile(hero, damageProfile);
      if (profile != null && !this.entity.level().isClientSide) {
         profile.apply(this.entity, null, new CustomDamageSourceSH(this.entity.level(), deathMessage), amount, false);
      }
   }

   @Override
   public void hurtByAttacker(JSHero hero, String damageProfile, String deathMessage, float amount, JSEntity attacker) {
      DamageProfile profile = HeroPackHeroLoader.getDamageProfile(hero, damageProfile);
      if (profile != null && !this.entity.level().isClientSide) {
         Entity e = AccessorType.getEntity(attacker);
         // Port: sem atacante, a fonte com entidade quebraria (o tipo de dano vem do mundo dela); usa a sem atacante.
         if (e == null) {
            profile.apply(this.entity, null, new CustomDamageSourceSH(this.entity.level(), deathMessage), amount, false);
         } else {
            profile.apply(this.entity, e, new CustomEntityDamageSourceSH(e, deathMessage), amount, false);
         }
      }
   }

   @Override
   public boolean equals(Object obj) {
      if (obj == this) {
         return true;
      } else if (!(obj instanceof JSEntityLiving)) {
         return false;
      } else {
         JSEntityLiving other = (JSEntityLiving)obj;
         return this.entity == other.entity;
      }
   }
}
