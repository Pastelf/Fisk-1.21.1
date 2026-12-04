package com.fiskmods.heroes.client.render.hero.property;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.pack.json.cloud.JsonCloud;
import com.fiskmods.heroes.client.particle.SHParticlesClient;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.util.Phase;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** A nuvem de fumaça em volta do herói (a forma de sombra do Obsidian e do Anti-Monitor). */
public class RenderPropCloud extends AbstractRenderPropCloud {
   @Override
   void onClientTick(LivingEntity entity, HeroIteration iter, int slot, Phase phase) {
      if (phase == Phase.END && this.cloudHolder != null && (slot < 0 || slot == iter.hero.getCorePieceOfSet()) && this.isActive(entity)) {
         JsonCloud cloud = this.getCloud();
         if (cloud != null) {
            double x = entity.getX();
            double y = entity.getBoundingBox().minY + (double)(entity.getBbHeight() / 2.0F);
            double z = entity.getZ();
            double spread = 0.2F;
            double m = 1.0;
            double m1 = 0.0;
            int thickness = 4;
            if (FiskHeroes.proxy.isClientPlayer(entity) && SHParticlesClient.isFirstPerson()) {
               spread *= 6.0;
               m = -0.5;
               thickness = 1;
            }

            Vec3 motion = entity.getDeltaMovement();
            for (int i = 0; i < thickness; i++) {
               SHParticlesClient.spawnCloudSmoke(
                  entity.level(),
                  cloud.color,
                  x + (Math.random() * 2.0 - 1.0) * spread,
                  y + (Math.random() * 2.0 - 1.0) * spread,
                  z + (Math.random() * 2.0 - 1.0) * spread,
                  motion.x * m + (Math.random() * 2.0 - 1.0) * m1,
                  motion.y * m + (Math.random() * 2.0 - 1.0) * m1,
                  motion.z * m + (Math.random() * 2.0 - 1.0) * m1
               );
            }
         }
      }
   }
}
