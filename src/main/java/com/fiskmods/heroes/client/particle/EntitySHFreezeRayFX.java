package com.fiskmods.heroes.client.particle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;

/** O raio congelante: um ponto branco e, parado no ar, outro azul ao lado. */
public class EntitySHFreezeRayFX extends TextureSheetParticle {
   private float flameScale;

   public EntitySHFreezeRayFX(ClientLevel world, double x, double y, double z, double motionX, double motionY, double motionZ) {
      super(world, x, y, z, motionX, motionY, motionZ);
      this.xd = this.xd * 0.01F + motionX;
      this.yd = this.yd * 0.01F + motionY;
      this.zd = this.zd * 0.01F + motionZ;
      this.flameScale = this.quadSize;
      this.rCol = 1.0F;
      this.gCol = 1.0F;
      this.bCol = 1.0F;
      this.lifetime = 3;
      this.setSprite(SHParticlesClient.vanillaSprite(7));
      if (motionY == 0.0) {
         int divider = 10;
         EntitySHFreezeRayFX entity = new EntitySHFreezeRayFX(
            world,
            x + (this.random.nextDouble() - 0.5) / (double)divider,
            y + (this.random.nextDouble() - 0.5) / (double)divider,
            z + (this.random.nextDouble() - 0.5) / (double)divider,
            motionX,
            1.0,
            motionZ
         );
         entity.rCol = 0.4F;
         entity.gCol = 0.70000005F;
         entity.bCol = 1.0F;
         entity.yd = 0.0;
         Minecraft.getInstance().particleEngine.add(entity);
      }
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
   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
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
         this.xd *= 0.7F;
         this.zd *= 0.7F;
      }
   }
}
