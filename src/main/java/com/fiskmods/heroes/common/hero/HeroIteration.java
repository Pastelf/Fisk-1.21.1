package com.fiskmods.heroes.common.hero;

import com.fiskmods.heroes.client.pack.json.hero.SlotType;
import com.fiskmods.heroes.common.BackupList;
import com.fiskmods.heroes.common.BackupMap;
import com.google.common.base.Objects;
import com.google.common.collect.ImmutableSet;
import java.util.Comparator;
import java.util.Map;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.locale.Language;

public class HeroIteration implements Comparable<HeroIteration> {
   private static final Comparator<HeroIteration> COMPARATOR = Comparator.<HeroIteration, Hero>comparing(t -> t.hero)
      .thenComparing((o1, o2) -> o1.isDefault() ? -1 : (o2.isDefault() ? 1 : 0))
      .thenComparing(Comparator.comparing(HeroIteration::getLocalizedIterName));
   static final BackupMap<String, HeroIteration> REGISTRY = new BackupMap<>();
   static final BackupList<String> ID_REGISTRY = new BackupList<>();
   public final Hero hero;
   public final String key;
   final int id;
   private final String domain;
   private final String name;
   private final String[] armor = new String[4];
   private final Object vanityUnlock; // STUB(port): era uma Achievement (vira advancement na Fase 6)
   public final String soundProfile;
   public final int maskToggleTicks;
   public final boolean disableMask;
   private final ResourceLocation registryName;
   private final String fullName;

   HeroIteration(Hero hero, int id, String key, HeroIteration.Candidate candidate) {
      this.hero = hero;
      this.key = key;
      this.id = id;
      if (candidate != null) {
         System.arraycopy(candidate.armor, 0, this.armor, 0, 4);
         this.domain = candidate.domain;
      } else {
         this.domain = hero.getDomain();
      }

      String s = Hero.getNameForHero(hero);
      this.registryName = this.isDefault() ? hero.getRegistryName() : ResourceLocation.parse(s + "_" + key);
      this.fullName = this.isDefault() ? s : s + "/" + key;
      if (candidate != null) {
         this.name = candidate.name;
         this.soundProfile = candidate.soundProfile;
         this.maskToggleTicks = candidate.maskToggleTicks;
         this.disableMask = candidate.disableMask;
      } else {
         this.name = null;
         this.soundProfile = null;
         this.maskToggleTicks = 5;
         this.disableMask = false;
      }

      if (candidate != null && candidate.vanity != null) {
         if ((this.vanityUnlock = null) != null) { // STUB(port): CommonProxy.ACHIEVEMENTS.get(candidate.vanity) e AchievementSH.VANITY_UNLOCKS
         }
      } else {
         this.vanityUnlock = null;
      }

      REGISTRY.put(this.getName(), this);
      ID_REGISTRY.add(ID_REGISTRY.size(), this.getName());
   }

   public String getDomain() {
      return this.domain;
   }

   public boolean hasVanity(Player player) {
      return player.getAbilities().instabuild; // STUB(port): || SHPlayerData.getData(player).vanityCollection.contains(this)
   }

   public boolean isVanity() {
      return this.vanityUnlock != null;
   }

   public Object getVanityUnlock() {
      return this.vanityUnlock;
   }

   public String getArmorOverride(int slot) {
      return this.armor[slot];
   }

   public ItemStack createHelmet() {
      return this.createArmor(0);
   }

   public ItemStack createChestplate() {
      return this.createArmor(1);
   }

   public ItemStack createLeggings() {
      return this.createArmor(2);
   }

   public ItemStack createBoots() {
      return this.createArmor(3);
   }

   public ItemStack createArmor(int slot) {
      return slot < 0 ? null : ItemHeroArmor.create(this.hero.getItem(slot), this, false);
   }

   public ItemStack createArmorCore() {
      return this.createArmor(this.hero.getCorePieceOfSet());
   }

   public ItemStack[] createArmorStacks() {
      return new ItemStack[]{this.createHelmet(), this.createChestplate(), this.createLeggings(), this.createBoots()};
   }

   public ResourceLocation getRegistryName() {
      return this.registryName;
   }

   public String getName() {
      return this.fullName;
   }

   public String getLocalizedIterName() {
      return Language.getInstance().getOrDefault(this.isDefault() && this.name == null ? "hero.iteration.default" : this.name);
   }

   public boolean hasName() {
      return this.name != null || !this.isDefault();
   }

   public int getId() {
      return this.id;
   }

   public boolean isDefault() {
      return this.id < 0;
   }

   @Override
   public int hashCode() {
      return 31 * (this.hero == null ? 0 : this.hero.hashCode()) + (this.key == null ? 0 : this.key.hashCode());
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      } else if (!(obj instanceof HeroIteration)) {
         return false;
      } else {
         HeroIteration other = (HeroIteration)obj;
         return Objects.equal(this.key, other.key) && Objects.equal(this.hero, other.hero);
      }
   }

   @Override
   public String toString() {
      return this.getName();
   }

   public int compareTo(HeroIteration o) {
      return COMPARATOR.compare(this, o);
   }

   public static ImmutableSet<String> getKeys() {
      return ImmutableSet.copyOf(REGISTRY.keySet());
   }

   public static ImmutableSet<HeroIteration> getValues() {
      return ImmutableSet.copyOf(REGISTRY.values());
   }

   public static HeroIteration get(String key) {
      return REGISTRY.get(Hero.REGISTRY.namespace(key));
   }

   public static String getName(int index) {
      return ID_REGISTRY.get(index);
   }

   public static String getName(HeroIteration iter) {
      return iter != null ? iter.getName() : null;
   }

   public static int indexOf(String key) {
      return ID_REGISTRY.indexOf(key);
   }

   public static HeroIteration getDefault(Hero hero) {
      return hero != null ? hero.getDefault() : null;
   }

   public static HeroIteration lookup(String key) {
      return key.indexOf(47) != -1 ? get(key) : getDefault(Hero.getHeroFromName(key));
   }

   public static class Candidate {
      public final String domain;
      public final String name;
      public final String[] armor = new String[4];
      public String vanity;
      public String soundProfile;
      public int maskToggleTicks = 5;
      public boolean disableMask;

      public Candidate(String domain, String name) {
         this.domain = domain;
         this.name = name;
      }

      public static HeroIteration.Candidate parse(String domain, ResourceLocation id, String key, Object value) {
         String name = null;
         if (!(value instanceof Map)) {
            if (!key.isEmpty() && !(name = String.valueOf(value)).isEmpty()) {
               return new HeroIteration.Candidate(domain, name);
            }
         } else {
            Map map = (Map)value;
            if (map.containsKey("name") && !(name = String.valueOf(map.get("name"))).isEmpty() || key.equals("$DEFAULT")) {
               HeroIteration.Candidate candidate = new HeroIteration.Candidate(domain, name);
               Object obj = map.get("vanity");
               if (obj instanceof String) {
                  candidate.vanity = String.valueOf(obj);
               }

               obj = map.get("armor");
               if (obj instanceof Map) {
                  Map map1 = (Map)obj;

                  for (SlotType slot : SlotType.values()) {
                     if ((obj = map1.get(slot.name())) != null) {
                        candidate.armor[slot.ordinal()] = String.valueOf(obj);
                     }
                  }
               }

               obj = map.get("soundProfile");
               if (obj instanceof String) {
                  candidate.soundProfile = String.valueOf(obj);
               }

               obj = map.get("maskToggleTicks");
               if (obj instanceof Number) {
                  candidate.maskToggleTicks = ((Number)obj).intValue();
               }

               obj = map.get("disableMaskToggle");
               if (obj instanceof Boolean) {
                  candidate.disableMask = (Boolean)obj;
               }

               return candidate;
            }
         }

         return null;
      }
   }
}
