package com.fiskmods.heroes.client.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.ParticleTypes;

/**
 * A energia da estrela anã: azul, aditiva, crescendo e se apagando, soltando outras menores.
 * Port: o renderParticle trocava a mistura no meio do Tessellator (GL_ONE_MINUS_CONSTANT_ALPHA, aditiva com a
 * constante 0); aqui o tipo de render é o {@link SHParticleRenderTypes#ADDITIVE}. O "explode" do 1.7.10 é o POOF.
 */
public class EntitySHDwarfStarEnergyFX extends TextureSheetParticle {
   public EntitySHDwarfStarEnergyFX(ClientLevel world, double x, double y, double z, double motX, double motY, double motZ) {
      super(world, x, y, z, motX, motY, motZ);
      this.xd = motX;
      this.yd = motY;
      this.zd = motZ;
      float f = 0.7F + 0.3F * this.random.nextFloat();
      this.rCol = this.gCol = 0.4F * f;
      this.bCol = f;
      this.setSprite(SHParticlesClient.vanillaSprite(7));
      this.quadSize = this.quadSize * (1.5F + this.random.nextFloat() * 0.6F);
      this.lifetime = (int)(5.0 / (double)(this.random.nextFloat() * 0.5F + 0.7F));
      this.gravity = 0.0F;
   }

   @Override
   public void render(VertexConsumer buffer, Camera camera, float partialTicks) {
      float f0 = this.quadSize;
      float f1 = this.alpha;
      float f = ((float)(this.age - 1) + partialTicks) / (float)this.lifetime;
      this.quadSize *= 1.0F + 2.0F * f;
      this.alpha = Math.min(2.0F - 2.0F * f, 1.0F);
      super.render(buffer, camera, partialTicks);
      this.quadSize = f0;
      this.alpha = f1;
   }

   @Override
   protected int getLightColor(float partialTicks) {
      return 15728880;
   }

   @Override
   public ParticleRenderType getRenderType() {
      return SHParticleRenderTypes.ADDITIVE;
   }

   @Override
   public void tick() {
      this.setSprite(SHParticlesClient.vanillaSprite(Math.max(0, 7 - this.age * 7 / this.lifetime)));
      this.alpha = this.alpha + (this.random.nextFloat() * 2.0F - 1.0F) / 20.0F;
      if (this.random.nextFloat() < 0.03F) {
         float f = 0.9F;
         float f1 = 0.15F;
         double mx = this.xd * (double)f + (double)((this.random.nextFloat() - 0.5F) * f1);
         double my = this.yd * (double)f + (double)((this.random.nextFloat() - 0.5F) * f1) - 0.2;
         double mz = this.zd * (double)f + (double)((this.random.nextFloat() - 0.5F) * f1);
         EntitySHDwarfStarEnergyFX particle = new EntitySHDwarfStarEnergyFX(this.level, this.x, this.y, this.z, mx, my, mz);
         particle.alpha = this.alpha * 0.6F;
         particle.quadSize = this.quadSize * 0.8F;
         SHParticlesClient.spawnParticleClient(particle);
      }

      if (this.random.nextFloat() < 0.01F) {
         this.level.addParticle(ParticleTypes.POOF, this.x, this.y, this.z, 0.0, 0.0, 0.0);
      }

      float f = 0.75F;
      this.xd *= (double)f;
      this.yd *= (double)f;
      this.zd *= (double)f;
      super.tick();
   }
}
