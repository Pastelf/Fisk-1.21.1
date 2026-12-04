package com.fiskmods.heroes.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.util.Mth;

/** A aura de etérnio: pontos roxos girando em volta de onde nasceram. */
public class EntitySHEterniumAuraFX extends TextureSheetParticle {
   private final double originX;
   private final double originY;
   private final double originZ;
   private final int direction;

   public EntitySHEterniumAuraFX(ClientLevel world, double x, double y, double z, double motionX, double motionY, double motionZ) {
      super(world, x, y, z, motionX, motionY, motionZ);
      this.rCol = 0.5F + this.random.nextFloat() * 0.5F;
      this.gCol = this.random.nextFloat() * 0.4F;
      this.bCol = 0.9F + this.random.nextFloat() * 0.1F;
      this.originX = x;
      this.originY = y;
      this.originZ = z;
      this.setSprite(SHParticlesClient.vanillaSprite(0));
      this.setSize(0.02F, 0.02F);
      this.quadSize = this.quadSize * (this.random.nextFloat() * 0.6F + 0.5F);
      this.lifetime = (int)(20.0 / (Math.random() * 0.8 + 0.2));
      this.direction = this.random.nextInt(2) * 2 - 1;
      this.hasPhysics = false;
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
      float f = (float)(this.lifetime - this.age) / 8.0F * (float)this.direction;
      float f1 = 0.75F;
      this.x = this.originX + (double)(Mth.cos(f) * f1);
      this.y = this.originY + (double)(Mth.sin(f * 100.0F) * f1 / 2.0F);
      this.z = this.originZ + (double)(Mth.sin(f) * f1);
      if (++this.age > this.lifetime) {
         this.remove();
      }
   }
}
