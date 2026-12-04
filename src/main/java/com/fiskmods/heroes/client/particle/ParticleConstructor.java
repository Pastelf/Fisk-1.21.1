package com.fiskmods.heroes.client.particle;

import net.minecraft.world.level.Level;

/**
 * Cria uma partícula; devolve a partícula criada (um Particle, no cliente) ou null.
 * Port: o instantiate (que devolvia o EntityFX) saiu, para as classes comuns não citarem o Particle do cliente; quem
 * precisa da partícula (para mudar a escala) usa o {@link SHParticlesClient#scale}.
 */
public interface ParticleConstructor {
   Object create(Level world, double x, double y, double z, double motionX, double motionY, double motionZ) throws Exception;
}
