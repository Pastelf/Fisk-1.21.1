package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.hero.ItemHeroArmor;
import java.util.EnumMap;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Itens do mod (original: {@code common/item/ModItems}).
 * Os itens são portados nas Fases 3 a 6. Dados que ficavam em NBT viram data components
 * ({@link com.fiskmods.heroes.common.component.SHDataComponents}).
 */
public final class ModItems {
    public static final DeferredRegister.Items REGISTER = DeferredRegister.createItems(FiskHeroes.MODID);
    public static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS = DeferredRegister.create(Registries.ARMOR_MATERIAL, FiskHeroes.MODID);

    /**
     * Material dos trajes. Como no original (EnumHelper.addArmorMaterial("FISKHEROES", 125, new int[4], 0)), a defesa
     * vanilla é zero: a proteção vem do atributo DAMAGE_REDUCTION de cada herói (ISpecialArmor, Fase 4).
     * STUB(port): a camada de textura é a do ferro até o render dos trajes (Fase 5); conserto com tutridium entra
     * junto com o item.
     */
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> MATERIAL_SUPERHERO = ARMOR_MATERIALS.register("superhero",
            () -> new ArmorMaterial(Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
                for (ArmorItem.Type type : ArmorItem.Type.values()) {
                    map.put(type, 0);
                }
            }), 0, SoundEvents.ARMOR_EQUIP_GENERIC, () -> Ingredient.EMPTY,
                    List.of(new ArmorMaterial.Layer(ResourceLocation.withDefaultNamespace("iron"))), 0.0F, 0.0F));

    /** As 4 peças, na ordem do original (0 = capacete ... 3 = botas). */
    @SuppressWarnings("unchecked")
    public static final DeferredItem<ItemHeroArmor>[] heroArmor = new DeferredItem[4];

    static {
        String[] armorPieces = new String[]{"helmet", "chestplate", "leggings", "boots"};
        for (int i = 0; i < heroArmor.length; i++) {
            int piece = i;
            heroArmor[i] = REGISTER.register("superhero_" + armorPieces[i], () -> new ItemHeroArmor(piece, MATERIAL_SUPERHERO));
        }
    }

    private ModItems() {
    }

    public static Holder<ArmorMaterial> superheroMaterial() {
        return MATERIAL_SUPERHERO;
    }

    public static Item.Properties armorProperties() {
        return new Item.Properties().durability(1024);
    }
}
