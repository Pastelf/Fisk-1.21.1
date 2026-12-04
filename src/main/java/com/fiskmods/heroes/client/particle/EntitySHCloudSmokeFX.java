package com.fiskmods.heroes.client.particle;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.pack.json.cloud.ParticleColor;
import com.fiskmods.heroes.client.pack.json.cloud.ParticleColors;
import com.fiskmods.heroes.util.FiskMath;
import net.minecraft.client.multiplayer.ClientLevel;

/** A fumaça de uma nuvem de partículas (JsonCloud), com a cor mudando ao longo da vida (a sombra do Obsidian). */
public class EntitySHCloudSmokeFX extends EntitySHSmokeFX {
   protected ParticleColors colors;

   public EntitySHCloudSmokeFX(ClientLevel world, ParticleColor[] color, double x, double y, double z, double motionX, double motionY, double motionZ) {
      super(world, x, y, z, motionX, motionY, motionZ);
      this.setParticleScale(this.random.nextFloat() * 4.0F + 2.0F);
      this.lifetime = (int)(14.0 / ((double)this.random.nextFloat() * 0.5 + 0.5)) + 2;
      this.colors = new ParticleColors(color, this.random);
      this.hasPhysics = true;
      this.updateColor();
   }

   private void updateColor() {
      // Port: era o ClientRenderHandler.renderTick (o tick parcial do último quadro), lido no tick como no original
      float f = ((float)this.age + FiskHeroes.proxy.getRenderTick()) / (float)this.lifetime;
      f = FiskMath.curveCrests(f * 2.0F);
      this.rCol = this.colors.red(f);
      this.gCol = this.colors.green(f);
      this.bCol = this.colors.blue(f);
   }

   @Override
   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      if (++this.age > this.lifetime) {
         this.remove();
      }

      this.updateColor();
      this.setParticleTextureIndex(7 - this.age * 8 / this.lifetime);
      this.move(this.xd, this.yd, this.zd);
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
