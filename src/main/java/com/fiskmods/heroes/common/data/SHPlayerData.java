package com.fiskmods.heroes.common.data;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.neoforge.common.util.INBTSerializable;
import org.jetbrains.annotations.UnknownNullability;

/**
 * Dados por jogador (antes um IExtendedEntityProperties "FiskHeroesPlayer").
 * Agora é um Data Attachment ({@link SHAttachments#PLAYER_DATA}) copiado na morte.
 * Na Fase 3 recebe o DataContainer com as DataVars do sistema de heróis.
 */
public class SHPlayerData implements INBTSerializable<CompoundTag> {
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
