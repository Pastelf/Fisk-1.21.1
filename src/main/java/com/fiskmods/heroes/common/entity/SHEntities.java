package com.fiskmods.heroes.common.entity;

import com.fiskmods.heroes.FiskHeroes;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Entidades (original: {@code common/entity/SHEntities}): projéteis, flechas, efeitos, Creetle etc. */
public final class SHEntities {
    public static final DeferredRegister<EntityType<?>> REGISTER = DeferredRegister.create(Registries.ENTITY_TYPE, FiskHeroes.MODID);

    private SHEntities() {
    }
}
