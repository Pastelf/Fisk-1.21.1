package com.fiskmods.heroes.common.hero;

import com.fiskmods.heroes.common.BackupMap;
import com.fiskmods.heroes.common.component.SHDataComponents;
import com.fiskmods.heroes.common.hero.augment.AugmentContainer;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.pack.HeroPackLoader;
import com.fiskmods.heroes.util.SHFormatHelper;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.core.NonNullList;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import com.fiskmods.heroes.FiskHeroes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

/**
 * As 4 peças de traje (capacete, peitoral, calça, botas). Cada peça serve para todos os heróis: o herói fica no
 * data component {@link SHDataComponents#HERO}.
 * Port: as tags de NBT viraram data components (HeroType → hero, Upgrades → upgrades, Equipment → weapons,
 * NeedsUnlock → needs_unlock). A tag "Temp" (índice numérico, usada nas abas criativas do 1.7.10 para sobreviver a um
 * reload) não é mais necessária, porque a aba da 1.21 é montada na hora.
 * STUB(port): tooltip com os poderes (addInformation), ícones por herói (Fase 5), redução de dano pelo
 * atributo DAMAGE_REDUCTION (ISpecialArmor/damageArmor, Fase 4), carga de táquions e o desbloqueio no fabricator.
 */
public class ItemHeroArmor extends ArmorItem {
   /** Iteração mostrada na aba criativa para cada herói (o padrão é -1, a iteração principal). */
   public static final Map<String, Integer> CREATIVE_TAB_ALT = new HashMap<>();
   private static final ArmorItem.Type[] TYPES = {ArmorItem.Type.HELMET, ArmorItem.Type.CHESTPLATE, ArmorItem.Type.LEGGINGS, ArmorItem.Type.BOOTS};
   public final int armorType;
   final BackupMap<String, String> registry = new BackupMap<>();

   public ItemHeroArmor(int armorPiece, Holder<ArmorMaterial> material) {
      super(material, TYPES[armorPiece], ModItems.armorProperties());
      this.armorType = armorPiece;
   }

   /** Port: era ModItems.heroArmor[slot] direto. */
   public static ItemHeroArmor piece(int slot) {
      return ModItems.heroArmor[slot].get();
   }

   @Override
   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);
      return this.canPlayerWear(player, stack) ? super.use(level, player, hand) : InteractionResultHolder.fail(stack);
   }

   @Override
   public boolean canEquip(ItemStack stack, EquipmentSlot armorType, LivingEntity entity) {
      if (super.canEquip(stack, armorType, entity)) {
         // STUB(port): o original deixa entidades de exibição (DisplayEntity) vestirem qualquer traje
         return !(entity instanceof Player player) || this.canPlayerWear(player, stack);
      } else {
         return false;
      }
   }

   public boolean canPlayerWear(Player player, ItemStack stack) {
      if (!isSurvival(stack)) {
         return true;
      } else {
         HeroIteration iter = get(stack);
         return iter == null || true; // STUB(port): FabricatorData.get(player).isUnlocked(iter.hero)
      }
   }

   public String getArmorType(ItemStack stack) {
      HeroIteration iter = get(stack);
      if (iter != null) {
         String s = iter.getArmorOverride(this.armorType);
         return s != null && !s.isEmpty() ? s : this.registry.getOrDefault(Hero.getNameForHero(iter.hero), "Unknown");
      } else {
         return "Unknown";
      }
   }

   public String getPieceName(Hero hero) {
      return this.registry.getOrDefault(Hero.getNameForHero(hero), "Unknown");
   }

   /** Port: era getItemStackDisplayName; o texto é montado com a língua carregada, como o StatCollector fazia. */
   @Override
   public Component getName(ItemStack stack) {
      HeroIteration iter = get(stack);
      if (iter == null) {
         return super.getName(stack);
      } else {
         Language lang = Language.getInstance();
         String name = iter.hero.getLocalizedName();
         String key = "item.superhero_armor.name";
         int i;
         if ((i = name.indexOf('/')) != -1) {
            name = name.substring(0, i);
         }

         List<String> args = new ArrayList<>(List.of(name, lang.getOrDefault(this.getArmorType(stack))));
         if (iter.hero.getVersion() != null) {
            key = key + ".version";
            args.add(lang.getOrDefault(iter.hero.getVersion()));
         }

         if (name.toLowerCase(Locale.ROOT).endsWith("s")) {
            key = key + ".alt";
         }

         return Component.literal(SHFormatHelper.translateFormatted(key, args.toArray()).trim());
      }
   }

   @Override
   public boolean isEnchantable(ItemStack stack) {
      return false; // STUB(port): o original só aceita livro de Inquebrável (isBookEnchantable)
   }

   public boolean register(Hero hero, String armorType) {
      return this.registry.put(Hero.getNameForHero(hero), armorType) == null;
   }

   /**
    * Port: substitui o getSubItems e o displayAllReleventItems da aba criativa. Como no original, os trajes ficam
    * agrupados por herói (as 4 peças juntas), em ordem de nome; a linha vazia a cada dois heróis não existe mais.
    */
   public static void fillCreativeTab(Consumer<ItemStack> output) {
      Map<Hero, ItemStack[]> map = new TreeMap<>();

      for (int slot = 0; slot < 4; slot++) {
         ItemHeroArmor item = piece(slot);
         for (String s : item.registry.keySet()) {
            Hero hero = Hero.getHeroFromName(s);
            if (hero != null && !hero.isHidden()) {
               ItemStack stack = create(item, hero.getIteration(CREATIVE_TAB_ALT.getOrDefault(s, -1)), true);
               if (!stack.isEmpty()) {
                  map.computeIfAbsent(hero, t -> new ItemStack[4])[slot] = stack;
               }
            }
         }
      }

      for (ItemStack[] stacks : map.values()) {
         for (ItemStack stack : stacks) {
            if (stack != null) {
               output.accept(stack);
            }
         }
      }
   }

   /** Todas as iterações de todos os heróis (era o getSubItems com tab == null, usado nas listas do livro). */
   public static void getListItems(ItemHeroArmor item, Consumer<ItemStack> output) {
      for (String s : item.registry.keySet()) {
         Hero hero = Hero.getHeroFromName(s);
         if (hero != null && !hero.isHidden()) {
            for (HeroIteration iter : hero.getIterations()) {
               ItemStack stack = create(item, iter, true);
               if (!stack.isEmpty()) {
                  output.accept(stack);
               }
            }
         }
      }
   }

   public static ItemStack create(Item item, HeroIteration iter, boolean creative) {
      if (item instanceof ItemHeroArmor armor && iter != null) {
         return !iter.hero.hasPieceOfSet(armor.armorType) ? ItemStack.EMPTY : set(new ItemStack(item), iter, creative);
      } else {
         return ItemStack.EMPTY;
      }
   }

   public static ItemStack create(Item item, Hero hero, boolean creative) {
      return create(item, hero.getDefault(), creative);
   }

   public static HeroIteration get(ItemStack stack) {
      String s = stack.get(SHDataComponents.HERO.get());
      return s == null ? null : HeroPackLoader.loaded().get(() -> HeroIteration.lookup(s)).orElse(null);
   }

   public static HeroIteration get(ItemStack stack, LivingEntity entity) {
      HeroIteration iter = get(stack);
      if (iter != null && isSurvival(stack) && entity instanceof Player) {
         return iter; // STUB(port): FabricatorData.get(player).isUnlocked(iter.hero) ? iter : null
      } else {
         return iter;
      }
   }

   /** O parâmetro creative ficou por compatibilidade: no original escolhia entre "Temp" e "HeroType". */
   public static ItemStack set(ItemStack stack, HeroIteration iter, boolean creative) {
      stack.set(SHDataComponents.HERO.get(), iter.getName());
      return stack;
   }

   public static AugmentContainer getUpgrades(ItemStack stack) {
      Integer hash = stack != null ? stack.get(SHDataComponents.UPGRADES.get()) : null;
      return hash != null ? new AugmentContainer(hash) : AugmentContainer.EMPTY;
   }

   public static ItemStack setUpgrades(ItemStack stack, AugmentContainer upgrades) {
      stack.set(SHDataComponents.UPGRADES.get(), upgrades.hashCode());
      return stack;
   }

   /** Armas guardadas no traje, por índice; sem o componente, as armas que o herói traz por padrão. Null se não houver. */
   public static ItemStack[] getWeapons(ItemStack stack) {
      HeroIteration iter;
      if (stack != null && (iter = get(stack)) != null) {
         ItemContainerContents contents = stack.get(SHDataComponents.WEAPONS.get());
         if (contents != null) {
            ItemStack[] weapons = new ItemStack[iter.hero.getWeaponStacks().size()];
            NonNullList<ItemStack> list = NonNullList.withSize(weapons.length, ItemStack.EMPTY);
            contents.copyInto(list);
            for (int i = 0; i < weapons.length; i++) {
               weapons[i] = list.get(i).isEmpty() ? null : list.get(i);
            }
            return weapons;
         }

         if (!iter.hero.getWeaponStacks().isEmpty()) {
            return iter.hero.getWeaponStacks().entries().map(t -> t.included ? t.value : null).toArray(ItemStack[]::new);
         }
      }

      return null;
   }

   public static ItemStack setWeapons(ItemStack stack, ItemStack[] weapons) {
      List<ItemStack> list = new ArrayList<>();
      if (weapons != null) {
         for (ItemStack weapon : weapons) {
            list.add(weapon != null ? weapon : ItemStack.EMPTY);
         }
      }

      stack.set(SHDataComponents.WEAPONS.get(), ItemContainerContents.fromItems(list));
      return stack;
   }

   public static boolean isSurvival(ItemStack stack) {
      return Boolean.TRUE.equals(stack.get(SHDataComponents.NEEDS_UNLOCK.get()));
   }

   public static ItemStack setSurvival(ItemStack stack, boolean survival) {
      stack.set(SHDataComponents.NEEDS_UNLOCK.get(), survival);
      return stack;
   }

   /** A textura vem do renderer do herói (só no cliente); null usa a do material (ferro). */
   @Override
   public ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, ArmorMaterial.Layer layer, boolean innerModel) {
      return FiskHeroes.proxy.getArmorTexture(stack, entity, this.armorType);
   }
}
