package com.fiskmods.heroes.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;

/** A faísca: um ponto laranja que cai, com luz cheia. */
public class EntitySHSparkFX extends TextureSheetParticle {
   public EntitySHSparkFX(ClientLevel world, double x, double y, double z, double motionX, double motionY, double motionZ) {
      super(world, x, y, z, 0.0, 0.0, 0.0);
      this.xd = motionX + (double)((float)(Math.random() * 2.0 - 1.0) * 0.05F);
      this.yd = motionY + (double)((float)(Math.random() * 2.0 - 1.0) * 0.05F);
      this.zd = motionZ + (double)((float)(Math.random() * 2.0 - 1.0) * 0.05F);
      this.rCol = 1.0F;
      this.gCol = 0.1F + this.random.nextFloat() * 0.5F;
      this.bCol = 0.0F;
      this.setSprite(SHParticlesClient.vanillaSprite(this.random.nextInt(3)));
      this.setSize(0.02F, 0.02F);
      this.quadSize = this.quadSize * (this.random.nextFloat() * 0.5F + 1.0F);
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
      super.tick();
      this.yd -= 0.05;
   }
}
