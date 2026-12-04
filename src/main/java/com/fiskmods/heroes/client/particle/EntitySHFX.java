package com.fiskmods.heroes.client.particle;

import com.fiskmods.heroes.FiskHeroes;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.resources.ResourceLocation;

/**
 * Uma partícula da folha de partículas do mod ({@code textures/particle/particles.png}, 16 x 16 quadros).
 * Port: era um EntityFX na camada 4; aqui a UV vem do quadro, como no EntityFX.renderParticle do 1.7.10, e o tipo de
 * render é o da folha ({@link SHParticleRenderTypes#translucent}). O setSize que guardava a posição saiu: o da 1.21 já
 * guarda.
 */
public class EntitySHFX extends SingleQuadParticle {
   public static final ResourceLocation PARTICLE_TEXTURES = ResourceLocation.fromNamespaceAndPath(FiskHeroes.MODID, "textures/particle/particles.png");
   protected int particleTextureIndexX;
   protected int particleTextureIndexY;

   protected EntitySHFX(ClientLevel world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public EntitySHFX(ClientLevel world, double x, double y, double z, double motionX, double motionY, double motionZ) {
      super(world, x, y, z, motionX, motionY, motionZ);
   }

   @Override
   public ParticleRenderType getRenderType() {
      return SHParticleRenderTypes.translucent(PARTICLE_TEXTURES);
   }

   public void setParticleTextureIndex(int index) {
      this.particleTextureIndexX = index % 16;
      this.particleTextureIndexY = index / 16;
   }

   @Override
   protected float getU0() {
      return (float)this.particleTextureIndexX / 16.0F;
   }

   @Override
   protected float getU1() {
      return this.getU0() + 0.0624375F;
   }

   @Override
   protected float getV0() {
      return (float)this.particleTextureIndexY / 16.0F;
   }

   @Override
   protected float getV1() {
      return this.getV0() + 0.0624375F;
   }
}
