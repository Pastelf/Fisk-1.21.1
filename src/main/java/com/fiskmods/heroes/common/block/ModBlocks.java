package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.FiskHeroes;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Blocos do mod (original: {@code common/block/ModBlocks}, 45 classes).
 * Os blocos são portados na Fase 6; cada um ganha blockstate, modelo e loot table em JSON.
 */
public final class ModBlocks {
    public static final DeferredRegister.Blocks REGISTER = DeferredRegister.createBlocks(FiskHeroes.MODID);

    private ModBlocks() {
    }
}
