package com.fiskmods.heroes.common.data;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.neoforge.common.util.INBTSerializable;
import org.jetbrains.annotations.UnknownNullability;

/**
 * Dados por entidade (antes um IExtendedEntityProperties "FiskHeroesEntity").
 * Agora é um Data Attachment ({@link SHAttachments#ENTITY_DATA}).
 */
public class SHEntityData implements INBTSerializable<CompoundTag> {
    private CompoundTag legacy = new CompoundTag();

    @Override
    public @UnknownNullability CompoundTag serializeNBT(HolderLookup.Provider provider) {
        return legacy.copy();
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag nbt) {
        legacy = nbt.copy();
    }
}
