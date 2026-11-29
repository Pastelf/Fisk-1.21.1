package com.fiskmods.heroes.common.potion;

import com.fiskmods.heroes.FiskHeroes;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Efeitos (as "potions" da 1.7.10 viram MobEffect). */
public final class SHPotions {
    public static final DeferredRegister<MobEffect> REGISTER = DeferredRegister.create(Registries.MOB_EFFECT, FiskHeroes.MODID);

    private SHPotions() {
    }
}
