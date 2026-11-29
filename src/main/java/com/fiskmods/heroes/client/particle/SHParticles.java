package com.fiskmods.heroes.client.particle;

import com.fiskmods.heroes.FiskHeroes;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Tipos de partícula (original: {@code client/particle/SHParticleType}). Os providers ficam no cliente. */
public final class SHParticles {
    public static final DeferredRegister<ParticleType<?>> REGISTER = DeferredRegister.create(Registries.PARTICLE_TYPE, FiskHeroes.MODID);

    private SHParticles() {
    }
}
