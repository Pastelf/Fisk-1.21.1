package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.FiskHeroes;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Itens do mod (original: {@code common/item/ModItems}).
 * Os itens são portados nas Fases 3 a 6. Dados que ficavam em NBT viram data components
 * ({@link com.fiskmods.heroes.common.component.SHDataComponents}).
 */
public final class ModItems {
    public static final DeferredRegister.Items REGISTER = DeferredRegister.createItems(FiskHeroes.MODID);

    private ModItems() {
    }
}
