package com.fiskmods.heroes.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;

/** A faísca de bala: salta para cima, esfria do laranja ao cinza e cai. */
public class EntitySHBulletSparkFX extends TextureSheetParticle {
   private int textureIndex;

   public EntitySHBulletSparkFX(ClientLevel world, double x, double y, double z, double motX, double motY, double motZ) {
      super(world, x, y, z, 0.0, 0.0, 0.0);
      this.xd = motX + (this.random.nextDouble() * 2.0 - 1.0) * 0.2F;
      this.yd = motY + this.random.nextDouble() * 2.0 * 0.2F;
      this.zd = motZ + (this.random.nextDouble() * 2.0 - 1.0) * 0.2F;
      this.rCol = 1.0F;
      this.gCol = 0.4F + this.random.nextFloat() * 0.2F;
      this.bCol = 0.2F;
      this.gravity = 2.0F;
      this.setTextureIndex(this.random.nextInt(2));
      this.setSize(0.02F, 0.02F);
      this.quadSize = this.quadSize * (this.random.nextFloat() * 0.5F + 1.0F);
      this.lifetime = (int)(3.0F / (this.random.nextFloat() * 0.6F + 0.4F));
   }

   private void setTextureIndex(int index) {
      this.textureIndex = index;
      this.setSprite(SHParticlesClient.vanillaSprite(index));
   }

   @Override
   protected int getLightColor(float partialTicks) {
      int i = super.getLightColor(partialTicks);
      return Math.min((i & 0xFF) + (int)(this.rCol * 2.0F * 255.0F), 240) | (i >> 16 & 0xFF) << 16;
   }

   @Override
   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
   }

   @Override
   public void tick() {
      super.tick();
      float t = 0.2F;
      this.rCol = this.rCol * (1.0F + (t / this.rCol - 1.0F) / 10.0F);
      this.gCol = this.gCol * (1.0F + (t / this.gCol - 1.0F) / 8.0F);
      this.bCol = this.bCol + (t - this.bCol) / 10.0F;
      if (this.textureIndex > 0 && this.random.nextFloat() < 0.2F) {
         this.setTextureIndex(0);
      }

      float f1 = 0.97F;
      this.xd *= (double)f1;
      this.yd *= (double)f1;
      this.zd *= (double)f1;
   }
}
