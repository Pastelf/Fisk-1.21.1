package com.fiskmods.heroes.client.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;

/** A bola de fogo: cresce e esmaece, do branco ao laranja, mais clara quanto mais opaca. */
public class EntitySHFlameBallFX extends EntitySHFX {
   private float baseScale;

   public EntitySHFlameBallFX(ClientLevel world, double x, double y, double z, double motionX, double motionY, double motionZ) {
      super(world, x, y, z, motionX, motionY, motionZ);
      this.xd = this.xd * 0.01 + motionX;
      this.yd = this.yd * 0.01 + motionY;
      this.zd = this.zd * 0.01 + motionZ;
      this.baseScale = 0.1F * (1.3F + this.random.nextFloat() * 0.5F);
      this.quadSize = this.baseScale;
      this.lifetime = (int)(3.0F / (this.random.nextFloat() * 0.8F + 0.2F)) + 4;
      this.setParticleTextureIndex(18 + this.random.nextInt(2));
   }

   @Override
   public void render(VertexConsumer buffer, Camera camera, float partialTicks) {
      float f5 = ((float)this.age + partialTicks) / (float)this.lifetime;
      this.alpha = 1.0F - f5;
      this.bCol = 1.0F - f5 * f5;
      this.gCol = 1.0F - f5 * f5 * 0.6F;
      super.render(buffer, camera, partialTicks);
   }

   @Override
   public float getQuadSize(float partialTicks) {
      float f5 = ((float)this.age + partialTicks) / (float)this.lifetime;
      return this.baseScale * (1.0F + f5 * f5 * 2.0F);
   }

   @Override
   public Particle scale(float scale) {
      this.baseScale *= scale;
      return this;
   }

   @Override
   protected int getLightColor(float partialTicks) {
      int i = super.getLightColor(partialTicks);
      return Math.min((i & 0xFF) + (int)(this.alpha * 2.0F * 255.0F), 240) | (i >> 16 & 0xFF) << 16;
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
