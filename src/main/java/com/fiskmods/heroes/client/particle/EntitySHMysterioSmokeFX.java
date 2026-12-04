package com.fiskmods.heroes.client.particle;

import com.fiskmods.heroes.FiskHeroes;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** A fumaça do Mystério: os 12 quadros de {@code mysterio_smoke.png}, enorme e lenta. */
public class EntitySHMysterioSmokeFX extends EntitySHTexturedFX {
   protected static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(FiskHeroes.MODID, "textures/particle/mysterio_smoke.png");
   private float baseScale;

   public EntitySHMysterioSmokeFX(ClientLevel world, double x, double y, double z, double motionX, double motionY, double motionZ) {
      super(world, x, y, z, motionX, motionY, motionZ);
      this.xd = this.xd * 0.01 + motionX;
      this.yd = this.yd * 0.01 + motionY;
      this.zd = this.zd * 0.01 + motionZ;
      this.baseScale = 0.1F * (8.0F + this.random.nextFloat() * 3.0F);
      this.quadSize = this.baseScale;
      this.lifetime = (int)(18.0F / (this.random.nextFloat() * 0.2F + 0.8F)) + 4;
      this.rCol = this.rCol - this.random.nextFloat() * 0.1F;
      this.bCol = this.gCol = this.rCol;
   }

   @Override
   public ResourceLocation getTexture() {
      return TEXTURE;
   }

   @Override
   public void render(VertexConsumer buffer, Camera camera, float partialTicks) {
      float f5 = ((float)this.age + partialTicks) / (float)this.lifetime;
      int i = Mth.floor(f5 * 12.0F);
      this.minU = (float)(i % 4) / 4.0F;
      this.maxU = this.minU + 0.26F;
      this.minV = (float)(i / 4) / 4.0F;
      this.maxV = this.minV + 0.25F;
      this.alpha = 1.0F - f5;
      this.quadSize = this.baseScale * (1.0F - f5 * f5 * 0.5F);
      super.render(buffer, camera, partialTicks);
   }

   @Override
   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      if (++this.age >= this.lifetime) {
         this.remove();
      }

      this.yd += 0.004F;
      this.move(this.xd, this.yd, this.zd);
      this.xd *= 0.96;
      this.yd *= 0.96;
      this.zd *= 0.96;
   }
}
