package com.fiskmods.heroes.common.tileentity;

import com.fiskmods.heroes.FiskHeroes;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Block entities (os "tile entities" da 1.7.10, pacote {@code common/tileentity}). */
public final class SHBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> REGISTER = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, FiskHeroes.MODID);

    private SHBlockEntities() {
    }
}
