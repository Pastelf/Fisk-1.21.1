package com.fiskmods.heroes.client.particle;

import net.neoforged.fml.loading.FMLEnvironment;

/**
 * Os tipos de partícula do mod, pelo nome que os emissores e o código usam.
 * Port: o construtor de cada tipo (a lambda com a classe da partícula) foi para o {@link SHParticlesClient#create}, para
 * o enum não citar classes do cliente; o FMLCommonHandler.getSide virou o FMLEnvironment.dist.
 * STUB(port): BARRIER (a barreira do FiskTag, fora do escopo) não cria nada.
 */
public enum SHParticleType {
   FLAME,
   SHORT_FLAME,
   FREEZE_RAY,
   QUANTUM_PARTICLE,
   BLUE_FLAME,
   FREEZE_SMOKE,
   THICK_SMOKE,
   SUBATOMIC_CHARGE,
   SHADOW_SMOKE,
   ETERNIUM_AURA,
   SPARK,
   BULLET_SPARK,
   SMOKE,
   SMOKE_SMALL,
   CRYO_SMOKE,
   ENERGY_SMOKE(true),
   FIREWORK_BACKGROUND(true),
   DWARF_STAR_ENERGY,
   FLAME_BALL,
   BIG_SMOKE,
   MYSTERIO_SMOKE,
   BARRIER;

   public final boolean isRGB;

   private SHParticleType(boolean rgb) {
      this.isRGB = rgb;
   }

   private SHParticleType() {
      this(false);
   }

   public void spawn(double x, double y, double z, double motionX, double motionY, double motionZ, double maxDistance) {
      if (FMLEnvironment.dist.isClient()) {
         SHParticlesClient.spawnParticleClient(this, x, y, z, motionX, motionY, motionZ, maxDistance);
      }
   }

   public void spawn(double x, double y, double z, double motionX, double motionY, double motionZ) {
      if (FMLEnvironment.dist.isClient()) {
         SHParticlesClient.spawnParticleClient(this, x, y, z, motionX, motionY, motionZ);
      }
   }
}
