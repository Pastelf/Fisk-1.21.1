package com.fiskmods.heroes.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.resources.ResourceLocation;

/**
 * Uma partícula com textura própria (a parte da textura vai de minU a maxV).
 * Port: o renderParticle do original ligava a textura e desenhava o quad com o próprio estado de GL (mistura normal,
 * sem profundidade, sem cull); aqui a textura vira o tipo de render ({@link SHParticleRenderTypes#translucent}) e o
 * quad é o da 1.21.
 */
public abstract class EntitySHTexturedFX extends SingleQuadParticle {
   protected float minU;
   protected float minV;
   protected float maxU = 1.0F;
   protected float maxV = 1.0F;

   public EntitySHTexturedFX(ClientLevel world, double x, double y, double z, double motionX, double motionY, double motionZ) {
      super(world, x, y, z, motionX, motionY, motionZ);
   }

   public abstract ResourceLocation getTexture();

   @Override
   public ParticleRenderType getRenderType() {
      return SHParticleRenderTypes.translucent(this.getTexture());
   }

   @Override
   protected float getU0() {
      return this.minU;
   }

   @Override
   protected float getU1() {
      return this.maxU;
   }

   @Override
   protected float getV0() {
      return this.minV;
   }

   @Override
   protected float getV1() {
      return this.maxV;
   }
}
