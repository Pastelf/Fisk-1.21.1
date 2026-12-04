package com.fiskmods.heroes.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;

/** A fumaça dos propulsores (Falcão, Homem de Ferro...): escura e curta, clareando até o cinza. */
public class EntitySHFlightSmokeFX extends EntitySHSmokeFX {
   public EntitySHFlightSmokeFX(ClientLevel world, double x, double y, double z, double motionX, double motionY, double motionZ) {
      super(world, x, y, z, motionX, motionY, motionZ);
      this.xd = motionX;
      this.yd = motionY;
      this.zd = motionZ;
      this.lifetime = (int)(3.0 / ((double)this.random.nextFloat() * 0.6 + 0.4));
      this.rCol = this.gCol = this.bCol = this.random.nextFloat() * 0.2F + 0.2F;
      this.setParticleScale(1.75F + this.random.nextFloat() * this.random.nextFloat() * 0.1F);
   }

   @Override
   public void tick() {
      super.tick();
      this.rCol = (float)((double)this.rCol + (0.4 - (double)this.rCol) / (double)this.lifetime);
      this.gCol = this.bCol = this.rCol;
   }

   public static class Small extends EntitySHFlightSmokeFX {
      public Small(ClientLevel world, double x, double y, double z, double motionX, double motionY, double motionZ) {
         super(world, x, y, z, motionX, motionY, motionZ);
         this.quadSize /= 1.5F;
      }
   }
}
