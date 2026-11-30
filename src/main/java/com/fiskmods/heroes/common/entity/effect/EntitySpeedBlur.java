package com.fiskmods.heroes.common.entity.effect;

import com.fiskmods.heroes.client.pack.json.trail.JsonTrail;
import com.fiskmods.heroes.common.hero.speedster.SpeedsterHelper;
import com.fiskmods.heroes.common.hero.speedster.TrailHandler;
import com.fiskmods.heroes.util.SHRenderHelper;
import java.util.LinkedList;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * Um ponto do rastro de um speedster: onde a entidade estava, com o jeito do corpo naquele instante.
 * Port: no original era uma EntityLivingBase só do cliente, posta no mundo (spawnEntityInWorld) para ser tickada e
 * desenhada. Na 1.21 uma entidade precisa de EntityType registrado (e de atributos, sendo LivingEntity), então aqui é
 * um objeto simples: o TrailHandler o tickla (tickBlurs) e o EffectTrail o desenha. Os campos de entidade que o
 * rastro usa (posição, rotações, balanço) ficaram como campos próprios, com a posição nos pés.
 */
public class EntitySpeedBlur {
   /** Port: o tamanho padrão da Entity no 1.7.10; os fatores dos raios eram sorteados antes do setSize. */
   private static final float DEFAULT_WIDTH = 0.6F;
   public LivingEntity anchorEntity;
   public JsonTrail trail;
   public float[] lightningFactor;
   public float[] particleFactor;
   public float[][] particleMotion;
   public float[][] particleOffset;
   public float[][] prevParticleOffset;
   public int progress;
   public boolean isDead;
   public double posX;
   public double posY;
   public double posZ;
   public float width;
   public float height;
   public int ticksExisted;
   public float renderYawOffset;
   public float rotationYawHead;
   public float rotationPitch;
   public float limbSwing;
   public float limbSwingAmount;
   public float swingProgress;

   public EntitySpeedBlur(LivingEntity entity) {
      this(entity, SpeedsterHelper.getJsonTrail(entity));
   }

   public EntitySpeedBlur(LivingEntity entity, JsonTrail trail) {
      this.anchorEntity = entity;
      this.trail = trail;
      if (this.trail.lightning != null) {
         this.lightningFactor = new float[this.trail.lightning.get().getDensity() * 2 + 1];

         for (int i = 0; i < this.lightningFactor.length; i++) {
            this.lightningFactor[i] = (float)((double)this.lightningFactor[i] + (Math.random() * 2.0 - 1.0) / 2.0 * (double)DEFAULT_WIDTH);
         }
      }

      if (this.trail.particles != null) {
         this.particleFactor = new float[this.trail.particles.getDensity() * 2 + 1];
         this.particleMotion = new float[this.trail.particles.getDensity()][3];
         this.particleOffset = new float[this.trail.particles.getDensity()][3];
         this.prevParticleOffset = new float[this.trail.particles.getDensity()][3];

         for (int i = 0; i < this.particleFactor.length; i++) {
            this.particleFactor[i] = (float)((double)this.particleFactor[i] + (Math.random() * 2.0 - 1.0) / 2.0 * (double)DEFAULT_WIDTH);
         }

         for (int i = 0; i < this.particleMotion.length; i++) {
            for (int j = 0; j < 3; j++) {
               this.particleMotion[i][j] = (float)(Math.random() * 2.0 - 1.0) * this.trail.particles.getMotion();
            }
         }
      }

      // Port: era (prevPosX, prevPosY - yOffset, prevPosZ); na 1.21 a posição já é a dos pés.
      this.posX = entity.xo;
      this.posY = entity.yo;
      this.posZ = entity.zo;
      this.width = entity.getBbWidth();
      this.height = entity.getBbHeight();
      this.ticksExisted = entity.tickCount;
      this.swingProgress = entity.attackAnim;
      this.renderYawOffset = entity.yBodyRot;
      this.rotationYawHead = entity.yHeadRot;
      this.rotationPitch = entity.getXRot();
      this.limbSwingAmount = entity.walkAnimation.speed();
      this.limbSwing = entity.walkAnimation.position();
   }

   public Vec3 getPosition() {
      return new Vec3(this.posX, this.posY, this.posZ);
   }

   public Vec3 getLightningPosVector(int index) {
      if (this.lightningFactor != null) {
         float f = this.trail.lightning.get().getDiffer() / 0.435F * this.anchorEntity.getBbWidth() / 0.6F;
         return new Vec3(
            this.posX + (double)(this.lightningFactor[index % this.lightningFactor.length] * f),
            this.posY,
            this.posZ + (double)(this.lightningFactor[(index + this.trail.lightning.get().getDensity()) % this.lightningFactor.length] * f)
         );
      } else {
         return this.getPosition();
      }
   }

   public float getLightningOffsetY(int index) {
      return this.lightningFactor != null ? this.lightningFactor[Math.min(index, this.lightningFactor.length - 1)] : 0.0F;
   }

   public Vec3 getParticlePosVector(int index) {
      if (this.particleFactor != null) {
         float scale = this.anchorEntity.getBbWidth() / 0.6F;
         float f = this.trail.particles.getDiffer() / 0.435F * scale;
         return new Vec3(
            this.posX
               + (double)(this.particleFactor[index % this.particleFactor.length] * f)
               + (double)(SHRenderHelper.interpolate(this.particleOffset[index][0], this.prevParticleOffset[index][0]) * scale),
            this.posY + (double)(SHRenderHelper.interpolate(this.particleOffset[index][1], this.prevParticleOffset[index][1]) * scale),
            this.posZ
               + (double)(this.particleFactor[(index + this.trail.particles.getDensity()) % this.particleFactor.length] * f)
               + (double)(SHRenderHelper.interpolate(this.particleOffset[index][2], this.prevParticleOffset[index][2]) * scale)
         );
      } else {
         return this.getPosition();
      }
   }

   public int getFade() {
      int fade = this.trail.fade;
      if (this.trail.particles != null) {
         fade = Math.max(fade, this.trail.particles.getFade());
      }

      return fade;
   }

   public void onUpdate() {
      if (++this.progress > this.getFade()) {
         this.isDead = true;
         LinkedList<EntitySpeedBlur> list = TrailHandler.getTrail(this.anchorEntity);
         list.remove(this);
      } else if (this.particleMotion != null) {
         for (int i = 0; i < this.particleMotion.length; i++) {
            for (int j = 0; j < 3; j++) {
               this.prevParticleOffset[i][j] = this.particleOffset[i][j];
               this.particleOffset[i][j] = this.particleOffset[i][j] + this.particleMotion[i][j];
               this.particleMotion[i][j] = this.particleMotion[i][j] * this.trail.particles.getSpeed();
            }
         }
      }
   }
}
