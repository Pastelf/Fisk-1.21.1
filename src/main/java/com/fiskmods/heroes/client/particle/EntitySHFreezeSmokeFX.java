package com.fiskmods.heroes.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;

/** A fumaça de gelo: grande e azulada. */
public class EntitySHFreezeSmokeFX extends EntitySHSmokeFX {
   public EntitySHFreezeSmokeFX(ClientLevel world, double x, double y, double z, double motionX, double motionY, double motionZ) {
      super(world, x, y, z, motionX, motionY, motionZ);
      this.setParticleScale(this.random.nextFloat() * this.random.nextFloat() * 16.0F + 1.0F);
      this.lifetime = (int)(8.0 / ((double)this.random.nextFloat() * 0.8 + 0.2)) + 2;
      this.rCol = this.random.nextFloat() * 0.3F + 0.7F;
      this.gCol = 1.0F;
      this.bCol = 1.0F;
   }
}
