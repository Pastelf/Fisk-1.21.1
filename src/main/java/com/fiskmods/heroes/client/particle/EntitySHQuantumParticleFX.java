package com.fiskmods.heroes.client.particle;

import com.fiskmods.heroes.util.FiskMath;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;

/** A partícula do Reino Quântico: verde, meio transparente, atravessando os blocos. */
public class EntitySHQuantumParticleFX extends TextureSheetParticle {
   public EntitySHQuantumParticleFX(ClientLevel world, double x, double y, double z, double motionX, double motionY, double motionZ) {
      super(world, x, y, z, motionX, motionY, motionZ);
      this.xd = this.xd * 0.01 + motionX;
      this.yd = this.yd * 0.01 + motionY;
      this.zd = this.zd * 0.01 + motionZ;
      this.rCol = 0.2F + this.random.nextFloat() * 0.6F;
      this.gCol = 0.7F;
      this.bCol = 0.3F;
      this.quadSize = 0.1F * (this.random.nextFloat() * 0.2F + 0.8F) * 4.0F;
      this.lifetime = (int)(20.0F / (this.random.nextFloat() * 0.9F + 0.1F));
      this.alpha = 0.5F;
      this.hasPhysics = false;
      this.setSprite(SHParticlesClient.vanillaSprite(this.random.nextInt(2)));
   }

   @Override
   public void render(VertexConsumer buffer, Camera camera, float partialTicks) {
      this.alpha = 0.8F * FiskMath.animate((float)this.age + partialTicks, (float)this.lifetime, 0.0F, 4.0F, 4.0F);
      super.render(buffer, camera, partialTicks);
   }

   @Override
   protected int getLightColor(float partialTicks) {
      return 15728880;
   }

   @Override
   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
   }
}
