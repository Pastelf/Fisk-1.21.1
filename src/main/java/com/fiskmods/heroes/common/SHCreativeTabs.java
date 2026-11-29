package com.fiskmods.heroes.common;

import com.fiskmods.heroes.common.hero.ItemHeroArmor;
import com.fiskmods.heroes.FiskHeroes;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * As 7 abas do original. Os ícones são provisórios (itens vanilla) até os itens originais serem portados:
 * suits → metahuman_log, items → tutridium_gem, blocks → tutridium_block, equipment → captain_americas_shield,
 * archery → compound_bow, firearms → bullet, display → display_stand.
 */
public final class SHCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> REGISTER = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, FiskHeroes.MODID);

    /** Trajes de todos os heróis carregados, agrupados por herói (ver ItemHeroArmor.fillCreativeTab). */
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> SUITS = REGISTER.register("suits", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.fiskheroes"))
            .icon(() -> new ItemStack(Items.WRITABLE_BOOK))
            .displayItems((params, output) -> ItemHeroArmor.fillCreativeTab(output::accept))
            .build());
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> ITEMS = tab("items", "itemGroup.fiskheroes.items", () -> new ItemStack(Items.EMERALD));
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> BLOCKS = tab("blocks", "itemGroup.fiskheroes.blocks", () -> new ItemStack(Items.EMERALD_BLOCK));
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> EQUIPMENT = tab("equipment", "itemGroup.fiskheroes.equipment", () -> new ItemStack(Items.SHIELD));
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> ARCHERY = tab("archery", "itemGroup.fiskheroes.archery", () -> new ItemStack(Items.BOW));
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> FIREARMS = tab("firearms", "itemGroup.fiskheroes.firearms", () -> new ItemStack(Items.CROSSBOW));
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> DISPLAY = tab("display", "itemGroup.fiskheroes.display", () -> new ItemStack(Items.ARMOR_STAND));

    private SHCreativeTabs() {
    }

    private static DeferredHolder<CreativeModeTab, CreativeModeTab> tab(String name, String langKey, Supplier<ItemStack> icon) {
        return REGISTER.register(name, () -> CreativeModeTab.builder()
                .title(Component.translatable(langKey))
                .icon(icon)
                .displayItems((params, output) -> {
                    // Preenchido conforme os itens forem portados.
                })
                .build());
    }
}
