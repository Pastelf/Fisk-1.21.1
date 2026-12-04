package com.fiskmods.heroes.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;

/** A chama azul (o primeiro quadro da folha do mod), encolhendo ao longo da vida. */
public class EntitySHBlueFlameFX extends EntitySHFX {
   private float flameScale;

   public EntitySHBlueFlameFX(ClientLevel world, double x, double y, double z, double motionX, double motionY, double motionZ) {
      super(world, x, y, z, motionX, motionY, motionZ);
      this.xd = motionX;
      this.yd = motionY;
      this.zd = motionZ;
      this.flameScale = this.quadSize;
      this.rCol = this.gCol = this.bCol = 1.0F;
      this.lifetime = (int)(5.0 / (Math.random() * 0.25 + 0.75));
      this.setParticleTextureIndex(0);
   }

   @Override
   public float getQuadSize(float partialTicks) {
      float f5 = ((float)this.age + partialTicks) / (float)this.lifetime;
      return this.flameScale * (1.0F - f5 * f5 * 0.5F);
   }

   @Override
   public Particle scale(float scale) {
      this.flameScale *= scale;
      return super.scale(scale);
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
      if (++this.age >= this.lifetime) {
         this.remove();
      }

      this.move(this.xd, this.yd, this.zd);
      this.xd *= 0.96;
      this.yd *= 0.96;
      this.zd *= 0.96;
      if (this.onGround) {
         this.xd *= 0.7;
         this.zd *= 0.7;
      }
   }
}
