package com.fiskmods.heroes.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;

/** A fumaça grossa: escura, grande e lenta, encolhendo ao longo de vários segundos. */
public class EntitySHThickSmokeFX extends EntitySHSmokeFX {
   public EntitySHThickSmokeFX(ClientLevel world, double x, double y, double z, double motionX, double motionY, double motionZ) {
      super(world, x, y, z, motionX, motionY, motionZ);
      this.setParticleScale(this.random.nextFloat() * this.random.nextFloat() * 16.0F + 4.0F);
      this.lifetime = (int)(180.0 / ((double)this.random.nextFloat() * 0.5 + 0.5)) + 2;
      this.rCol = this.gCol = this.bCol = this.random.nextFloat() * 0.3F + 0.2F;
   }

   @Override
   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      if (++this.age >= this.lifetime) {
         this.remove();
      }

      this.alpha = 1.0F;
      this.yd = this.yd + 0.002 / (double)this.getParticleScale() * (double)this.random.nextFloat();
      this.move(this.xd, this.yd, this.zd);
      this.setParticleTextureIndex(7 - this.age * 8 / this.lifetime);
      double d = 0.95;
      this.xd *= d;
      this.yd *= d;
      this.zd *= d;
      this.quadSize = this.quadSize - this.quadSize / (float)this.lifetime;
      if (this.onGround) {
         this.xd *= 0.7;
         this.zd *= 0.7;
      }
   }
}
