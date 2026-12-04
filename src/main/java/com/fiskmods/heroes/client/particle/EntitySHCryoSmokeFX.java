package com.fiskmods.heroes.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;

/** A fumaça de gelo da Nevasca, menor. */
public class EntitySHCryoSmokeFX extends EntitySHFreezeSmokeFX {
   public EntitySHCryoSmokeFX(ClientLevel world, double x, double y, double z, double motionX, double motionY, double motionZ) {
      super(world, x, y, z, motionX, motionY, motionZ);
      this.setParticleScale(this.random.nextFloat() * this.random.nextFloat() * 1.0F + 1.0F);
   }
}
