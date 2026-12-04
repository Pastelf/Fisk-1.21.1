package com.fiskmods.heroes.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;

/** A carga subatômica (o quadro 17 da folha do mod): atravessa os blocos e some ao tocar o chão. */
public class EntitySHSubatomicChargeFX extends EntitySHFX {
   private float flameScale;

   public EntitySHSubatomicChargeFX(ClientLevel world, double x, double y, double z, double motionX, double motionY, double motionZ) {
      super(world, x, y, z, motionX, motionY, motionZ);
      this.xd = this.xd * 0.01F + motionX;
      this.yd = this.yd * 0.01F + motionY;
      this.zd = this.zd * 0.01F + motionZ;
      this.flameScale = this.quadSize;
      this.rCol = 1.0F;
      this.gCol = 1.0F;
      this.bCol = 1.0F;
      this.lifetime = 20;
      this.hasPhysics = false;
      this.setParticleTextureIndex(17);
   }

   @Override
   public float getQuadSize(float partialTicks) {
      float f5 = ((float)this.age + partialTicks) / (float)this.lifetime;
      return this.flameScale * (1.0F - f5 * f5 * 0.5F) * 0.75F;
   }

   @Override
   protected int getLightColor(float partialTicks) {
      return 15728880;
   }

   @Override
   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      if (this.age++ >= this.lifetime) {
         this.remove();
      }

      this.move(this.xd, this.yd, this.zd);
      this.xd *= 0.96F;
      this.yd *= 0.96F;
      this.zd *= 0.96F;
      if (this.onGround) {
         this.remove();
      }
   }
}
