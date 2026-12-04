package com.fiskmods.heroes.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;

/** A chama: o quadro do fogo do vanilla, encolhendo ao longo da vida, com luz cheia. */
public class EntitySHFlameFX extends TextureSheetParticle {
   private float flameScale;

   public EntitySHFlameFX(ClientLevel world, double x, double y, double z, double motionX, double motionY, double motionZ) {
      super(world, x, y, z, motionX, motionY, motionZ);
      this.xd = this.xd * 0.01F + motionX;
      this.yd = this.yd * 0.01F + motionY;
      this.zd = this.zd * 0.01F + motionZ;
      // o original sorteava uma posição (d6) que não usava; ficou de fora
      this.flameScale = this.quadSize;
      this.rCol = this.gCol = this.bCol = 1.0F;
      this.lifetime = (int)(8.0 / (Math.random() * 0.8 + 0.2)) + 4;
      this.setSprite(SHParticlesClient.vanillaSprite("flame"));
   }

   @Override
   public float getQuadSize(float partialTicks) {
      float f5 = ((float)this.age + partialTicks) / (float)this.lifetime;
      return this.flameScale * (1.0F - f5 * f5 * 0.5F);
   }

   @Override
   public Particle scale(float scale) {
      this.flameScale *= scale;
      return this;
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
