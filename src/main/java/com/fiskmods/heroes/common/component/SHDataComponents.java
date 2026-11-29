package com.fiskmods.heroes.common.component;

import com.fiskmods.heroes.FiskHeroes;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Data components (substituem o NBT dos ItemStacks da 1.7.10).
 * Ex.: herói do traje, iteração, munição, flechas da aljava.
 */
public final class SHDataComponents {
    public static final DeferredRegister.DataComponents REGISTER =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, FiskHeroes.MODID);

    private SHDataComponents() {
    }

    @SuppressWarnings("unused")
    private static <T> DataComponentType.Builder<T> builder() {
        return DataComponentType.builder();
    }
}
