package com.fiskmods.heroes.client.particle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;

/**
 * A fumaça do mod: os 8 quadros da fumaça genérica do vanilla, do maior para o menor ao longo da vida.
 * Port: era um EntityFX. O particleScale virou o quadSize (0,1 por unidade, como o tamanho do 1.7.10), o
 * setParticleTextureIndex virou o sprite generic_N do atlas de partículas, e a velocidade que o construtor do Particle
 * da 1.21 sorteia é trocada pela do original.
 */
public abstract class EntitySHSmokeFX extends TextureSheetParticle {
   protected EntitySHSmokeFX(ClientLevel world, double x, double y, double z, double motionX, double motionY, double motionZ) {
      super(world, x, y, z, motionX, motionY, motionZ);
      this.xd = motionX + (double)((float)(Math.random() * 2.0 - 1.0) * 0.05F);
      this.yd = motionY + (double)((float)(Math.random() * 2.0 - 1.0) * 0.05F);
      this.zd = motionZ + (double)((float)(Math.random() * 2.0 - 1.0) * 0.05F);
      this.rCol = this.gCol = this.bCol = this.random.nextFloat() * 0.3F + 0.7F;
      this.setParticleScale(this.random.nextFloat() * this.random.nextFloat() * 6.0F + 1.0F);
      this.lifetime = (int)(16.0 / ((double)this.random.nextFloat() * 0.8 + 0.2)) + 2;
      this.setParticleTextureIndex(7);
   }

   protected void setParticleScale(float scale) {
      this.quadSize = 0.1F * scale;
   }

   /** O quadro da fumaça genérica (0 a 7). */
   protected void setParticleTextureIndex(int index) {
      ResourceLocation id = ResourceLocation.withDefaultNamespace("generic_" + Math.max(0, Math.min(index, 7)));
      // o atlas de partículas é do ParticleEngine (registrado no TextureManager), não dos modelos (getTextureAtlas)
      TextureAtlas atlas = (TextureAtlas)Minecraft.getInstance().getTextureManager().getTexture(TextureAtlas.LOCATION_PARTICLES);
      this.setSprite(atlas.getSprite(id));
   }

   @Override
   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      if (++this.age >= this.lifetime) {
         this.remove();
      }

      this.yd += 0.004;
      this.move(this.xd, this.yd, this.zd);
      this.setParticleTextureIndex(7 - this.age * 8 / this.lifetime);
      double d = 0.9;
      this.xd *= d;
      this.yd *= d;
      this.zd *= d;
      if (this.onGround) {
         this.xd *= 0.7;
         this.zd *= 0.7;
      }
   }

   @Override
   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
   }
}
