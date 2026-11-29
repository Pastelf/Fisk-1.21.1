package com.fiskmods.heroes.common.container;

import com.fiskmods.heroes.FiskHeroes;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Menus (os "containers" da 1.7.10; antes abertos pelo SHGuiHandler). */
public final class SHMenus {
    public static final DeferredRegister<MenuType<?>> REGISTER = DeferredRegister.create(Registries.MENU, FiskHeroes.MODID);

    private SHMenus() {
    }
}
