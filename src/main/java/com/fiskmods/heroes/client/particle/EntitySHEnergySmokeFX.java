package com.fiskmods.heroes.client.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;

/** A fumaça de energia: meio transparente, na cor dada (a "velocidade" é a cor), com luz cheia. */
public class EntitySHEnergySmokeFX extends TextureSheetParticle {
   public EntitySHEnergySmokeFX(ClientLevel world, double x, double y, double z, double red, double green, double blue) {
      super(world, x, y, z, 0.0, 0.0, 0.0);
      this.xd = this.yd = this.zd = 0.0;
      this.quadSize = 0.1F * (this.random.nextFloat() * this.random.nextFloat() * 1.0F + 1.0F);
      this.lifetime = (int)(16.0 / ((double)this.random.nextFloat() * 0.3 + 0.7)) + 2;
      this.rCol = (float)red;
      this.gCol = (float)green;
      this.bCol = (float)blue;
      this.setSprite(SHParticlesClient.vanillaSprite(7));
   }

   @Override
   protected int getLightColor(float partialTicks) {
      return 15728880;
   }

   @Override
   public void render(VertexConsumer buffer, Camera camera, float partialTicks) {
      // Port: era o ClientRenderHandler.renderTick, que no desenho é o próprio partialTicks
      this.alpha = 0.5F - ((float)this.age + partialTicks) / (float)this.lifetime * 0.2F;
      super.render(buffer, camera, partialTicks);
   }

   @Override
   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
   }

   @Override
   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      if (++this.age >= this.lifetime) {
         this.remove();
      }

      this.yd = this.yd + (0.014 - (double)this.random.nextFloat() * 0.02);
      this.move(this.xd, this.yd, this.zd);
      this.setSprite(SHParticlesClient.vanillaSprite(Math.max(0, 7 - this.age * 8 / this.lifetime)));
      double d = 0.9;
      this.xd *= d;
      this.yd *= d;
      this.zd *= d;
      if (this.onGround) {
         this.xd *= 0.7;
         this.zd *= 0.7;
      }
   }
}
