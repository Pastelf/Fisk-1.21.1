package com.fiskmods.heroes.client.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.util.Mth;

/**
 * O clarão de fogos de artifício, na cor dada (a "velocidade" é a cor).
 * Port: o original desenhava a parte do clarão da folha do vanilla (u 0,25 a 0,5, v 0,125 a 0,375); na 1.21 é o sprite
 * {@code flash}. O tamanho não leva o 0,1 das outras partículas, como no original.
 */
public class EntitySHFireworkBackgroundFX extends TextureSheetParticle {
   private final float particleScale;

   public EntitySHFireworkBackgroundFX(ClientLevel world, double x, double y, double z, double r, double g, double b) {
      super(world, x, y, z);
      this.lifetime = 6;
      this.particleScale = 3.0F;
      this.setColor((float)r, (float)g, (float)b);
      this.setSprite(SHParticlesClient.vanillaSprite("flash"));
   }

   @Override
   public void render(VertexConsumer buffer, Camera camera, float partialTicks) {
      this.alpha = 0.8F - ((float)this.age + partialTicks - 1.0F) / (float)this.lifetime;
      super.render(buffer, camera, partialTicks);
   }

   @Override
   public float getQuadSize(float partialTicks) {
      return this.particleScale * Mth.sin(((float)this.age + partialTicks - 1.0F) / (float)this.lifetime * (float)Math.PI);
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
