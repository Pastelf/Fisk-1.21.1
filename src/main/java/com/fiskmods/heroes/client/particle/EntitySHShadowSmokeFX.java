package com.fiskmods.heroes.client.particle;

import com.fiskmods.heroes.client.pack.json.cloud.ParticleColor;
import net.minecraft.client.multiplayer.ClientLevel;

/** A fumaça de sombra: uma nuvem escura, menor e mais lenta. */
public class EntitySHShadowSmokeFX extends EntitySHCloudSmokeFX {
   private static final ParticleColor[] COLOR = new ParticleColor[]{
      new ParticleColor(0.1F, 0.1F), new ParticleColor(0.1F, 0.1F), new ParticleColor(0.12F, 0.12F)
   };

   public EntitySHShadowSmokeFX(ClientLevel world, double x, double y, double z, double motionX, double motionY, double motionZ) {
      super(world, COLOR, x, y, z, motionX, motionY, motionZ);
      this.quadSize = (float)((double)this.quadSize * 0.25);
      this.xd *= 0.25;
      this.yd *= 0.25;
      this.zd *= 0.25;
   }
}
