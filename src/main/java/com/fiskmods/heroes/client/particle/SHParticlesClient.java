package com.fiskmods.heroes.client.particle;

import com.fiskmods.heroes.client.pack.json.cloud.ParticleColor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.Level;

/**
 * Criar partículas no cliente.
 * Port: o original tinha o spawnParticleClient(EntityFX); aqui cada tipo tem o seu método, com parâmetros que o servidor
 * também conhece, para as propriedades (que o servidor carrega) não citarem as classes de partícula.
 * STUB(port): o resto do SHParticlesClient (os tipos registrados e o limite de partículas) entra com as partículas.
 */
public final class SHParticlesClient {
   private SHParticlesClient() {
   }

   public static void spawnCloudSmoke(Level world, ParticleColor[] color, double x, double y, double z, double motionX, double motionY, double motionZ) {
      if (world instanceof ClientLevel level) {
         Minecraft.getInstance().particleEngine.add(new EntitySHCloudSmokeFX(level, color, x, y, z, motionX, motionY, motionZ));
      }
   }

   /** A câmera em 1ª pessoa (era o gameSettings.thirdPersonView == 0). */
   public static boolean isFirstPerson() {
      return Minecraft.getInstance().options.getCameraType().isFirstPerson();
   }
}
