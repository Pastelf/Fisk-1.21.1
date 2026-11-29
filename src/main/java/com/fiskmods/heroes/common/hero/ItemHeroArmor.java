package com.fiskmods.heroes.common.hero;

import com.fiskmods.heroes.common.BackupMap;
import com.fiskmods.heroes.common.hero.augment.AugmentContainer;
import net.minecraft.world.item.ItemStack;

/**
 * As 4 peças de traje (capacete, peitoral, calça, botas), cada uma servindo a todos os heróis.
 * STUB(port): ainda não é um Item registrado; por enquanto só guarda, por herói, o nome da peça
 * (ex.: "item.superhero_armor.piece.cowl"), que é o que o carregamento dos heróis usa.
 * O item de verdade, com o herói num data component em vez de NBT, é o próximo item da Fase 3 ("Trajes").
 */
public class ItemHeroArmor {
   /** Port: era ModItems.heroArmor. */
   public static final ItemHeroArmor[] PIECES = {new ItemHeroArmor(0), new ItemHeroArmor(1), new ItemHeroArmor(2), new ItemHeroArmor(3)};
   public final int armorType;
   final BackupMap<String, String> registry = new BackupMap<>();

   public ItemHeroArmor(int armorPiece) {
      this.armorType = armorPiece;
   }

   public boolean register(Hero hero, String armorType) {
      return this.registry.put(Hero.getNameForHero(hero), armorType) == null;
   }

   public String getPieceName(Hero hero) {
      return this.registry.getOrDefault(Hero.getNameForHero(hero), "Unknown");
   }

   public static ItemStack create(ItemHeroArmor item, HeroIteration iter, boolean creative) {
      return ItemStack.EMPTY; // STUB(port)
   }

   public static AugmentContainer getUpgrades(ItemStack stack) {
      return null; // STUB(port): lê os upgrades do traje (antes NBT, vira data component)
   }

   public static boolean isSurvival(ItemStack stack) {
      return false; // STUB(port)
   }
}
