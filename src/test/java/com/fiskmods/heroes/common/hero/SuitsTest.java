package com.fiskmods.heroes.common.hero;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fiskmods.heroes.common.component.SHDataComponents;
import com.fiskmods.heroes.common.hero.augment.AugmentContainer;
import com.fiskmods.heroes.pack.TestPacks;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.locale.Language;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** Trajes: as 4 peças com o herói num data component, a leitura do traje vestido e a aba criativa. */
class SuitsTest {
    @BeforeAll
    static void init() throws Exception {
        TestPacks.reloadDefault();
    }

    private static ItemStack[] fullSet(HeroIteration iter) {
        ItemStack[] stacks = new ItemStack[4];
        for (int i = 0; i < 4; i++) {
            stacks[i] = ItemHeroArmor.create(ItemHeroArmor.piece(i), iter, false);
        }
        return stacks;
    }

    @Test
    void everyHeroHasAWearableSet() {
        assertEquals(67, Hero.REGISTRY.size());
        for (Hero hero : Hero.REGISTRY) {
            assertTrue(hero.getArmorSignature() != 0, hero.getName());
            for (HeroIteration iter : hero.getIterations()) {
                ItemStack[] stacks = fullSet(iter);
                for (int i = 0; i < 4; i++) {
                    if (hero.hasPieceOfSet(i)) {
                        assertSame(iter, ItemHeroArmor.get(stacks[i]), iter.getName());
                        assertFalse(ItemHeroArmor.piece(i).getArmorType(stacks[i]).equals("Unknown"), iter.getName());
                    } else {
                        assertTrue(stacks[i].isEmpty());
                    }
                }
                assertEquals(hero.getArmorSignature(), HeroTracker.getHeroSignature(stacks) & 15, iter.getName());
                assertSame(iter, HeroTracker.getHeroIter(stacks, null), iter.getName());
            }
        }
    }

    @Test
    void incompleteOrMixedSetsAreNotWorn() {
        Hero flash = Hero.getHeroFromName("fiskheroes:the_flash");
        Hero batman = Hero.getHeroFromName("fiskheroes:batman_dceu");
        ItemStack[] stacks = fullSet(flash.getDefault());

        stacks[0] = ItemStack.EMPTY;
        assertNull(HeroTracker.getHeroIter(stacks, null), "falta uma peça");

        stacks = fullSet(flash.getDefault());
        stacks[3] = ItemHeroArmor.create(ItemHeroArmor.piece(3), batman, false);
        assertNull(HeroTracker.getHeroIter(stacks, null), "heróis misturados");
        assertEquals(0, HeroTracker.getHeroSignature(stacks));

        stacks = fullSet(flash.getDefault());
        stacks[1] = new ItemStack(Items.IRON_CHESTPLATE);
        assertNull(HeroTracker.getHeroIter(stacks, null), "peça vanilla no meio");

        stacks = fullSet(flash.getDefault());
        ItemHeroArmor.setSurvival(stacks[0], true);
        assertEquals(16, HeroTracker.getHeroSignature(stacks) & 16);
        assertNull(HeroTracker.getHeroIter(stacks, h -> false), "traje de sobrevivência bloqueado");
        assertSame(flash.getDefault(), HeroTracker.getHeroIter(stacks, h -> true));
    }

    @Test
    void componentsRoundTrip() {
        Hero flash = Hero.getHeroFromName("fiskheroes:the_flash");
        ItemStack stack = ItemHeroArmor.create(ItemHeroArmor.piece(1), flash, false);
        ItemHeroArmor.setSurvival(stack, true);
        ItemHeroArmor.setUpgrades(stack, new AugmentContainer(5));
        ItemHeroArmor.setWeapons(stack, new ItemStack[]{null, new ItemStack(Items.BOW)});

        RegistryAccess access = RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);
        Tag tag = stack.save(access);
        ItemStack loaded = ItemStack.parseOptional(access, (net.minecraft.nbt.CompoundTag)tag);

        assertEquals("fiskheroes:the_flash", loaded.get(SHDataComponents.HERO.get()));
        assertSame(flash.getDefault(), ItemHeroArmor.get(loaded));
        assertTrue(ItemHeroArmor.isSurvival(loaded));
        assertEquals(5, ItemHeroArmor.getUpgrades(loaded).hashCode());
        assertTrue(ItemStack.matches(stack, loaded));
    }

    @Test
    void displayNameUsesHeroAndPiece() {
        // no JUnit do FML a língua é a do servidor, sem as traduções do mod; no jogo, o cliente carrega o en_us do mod
        Assumptions.assumeTrue(Language.getInstance().has("item.superhero_armor.name"), "traduções do mod não carregadas neste ambiente");
        Hero hero = Hero.getHeroFromName("fiskheroes:kid_flash");
        ItemStack cowl = ItemHeroArmor.create(ItemHeroArmor.piece(0), hero, false);
        String name = cowl.getHoverName().getString();
        assertTrue(name.contains("Cowl"), name);
        assertFalse(name.contains("%"), name);
    }

    @Test
    void creativeTabListsEveryVisibleSuitGroupedByHero() {
        List<ItemStack> list = new ArrayList<>();
        ItemHeroArmor.fillCreativeTab(list::add);
        int expected = 0;
        for (Hero hero : Hero.REGISTRY) {
            if (!hero.isHidden()) {
                expected += Integer.bitCount(hero.getArmorSignature());
            }
        }
        assertEquals(expected, list.size());
        // agrupado: as peças de um herói vêm em sequência
        Hero first = ItemHeroArmor.get(list.get(0)).hero;
        for (int i = 0; i < Integer.bitCount(first.getArmorSignature()); i++) {
            assertSame(first, ItemHeroArmor.get(list.get(i)).hero);
        }
        assertNotNull(first);
    }
}
