package com.fiskmods.heroes.common.component;

import com.fiskmods.heroes.FiskHeroes;
import com.mojang.serialization.Codec;
import java.util.function.Supplier;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.item.component.ItemContainerContents;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Data components (substituem o NBT dos ItemStacks da 1.7.10).
 * Os comentários dizem qual tag do original cada um substitui.
 */
public final class SHDataComponents {
    public static final DeferredRegister.DataComponents REGISTER =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, FiskHeroes.MODID);

    /** Traje: nome da iteração do herói (era a tag "HeroType"; a "Temp", com o índice numérico, deixou de ser necessária). */
    public static final Supplier<DataComponentType<String>> HERO = REGISTER.registerComponentType("hero",
            b -> b.persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8));

    /** Traje: upgrades instalados, como o hash do AugmentContainer (era a tag "Upgrades"). */
    public static final Supplier<DataComponentType<Integer>> UPGRADES = REGISTER.registerComponentType("upgrades",
            b -> b.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    /** Traje: armas guardadas no traje, cada uma no índice dela (era a lista "Equipment"). */
    public static final Supplier<DataComponentType<ItemContainerContents>> WEAPONS = REGISTER.registerComponentType("weapons",
            b -> b.persistent(ItemContainerContents.CODEC).networkSynchronized(ItemContainerContents.STREAM_CODEC).cacheEncoding());

    /** Traje feito no modo sobrevivência: só pode ser usado depois de desbloqueado no fabricator (era a tag "NeedsUnlock"). */
    public static final Supplier<DataComponentType<Boolean>> NEEDS_UNLOCK = REGISTER.registerComponentType("needs_unlock",
            b -> b.persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL));

    private SHDataComponents() {
    }
}
