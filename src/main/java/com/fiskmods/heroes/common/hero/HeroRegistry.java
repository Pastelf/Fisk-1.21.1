package com.fiskmods.heroes.common.hero;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.BackupList;
import com.fiskmods.heroes.common.BackupMap;
import com.fiskmods.heroes.common.hero.augment.AugmentSet;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.pack.HeroPack;
import com.fiskmods.heroes.pack.HeroPackDomainFilter;
import com.fiskmods.heroes.pack.HeroPackEngine;
import com.fiskmods.heroes.pack.IRestorableRegistry;
import com.fiskmods.heroes.pack.ReloadContainer;
import com.fiskmods.heroes.pack.exception.HeroPackException;
import com.google.common.collect.ImmutableSet;
import java.lang.annotation.ElementType;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforgespi.language.IModFileInfo;
import net.neoforged.neoforgespi.language.ModFileScanData;
import org.objectweb.asm.Type;

/**
 * Registro dos heróis (recarregável junto com os heropacks).
 * Port: o original estendia o RegistrySimple do vanilla; agora o mapa é próprio, com o mesmo comportamento
 * (aliases, remaps e IDs numéricos na ordem de injeção).
 * Port: os @HeroSupplier eram achados pelo ASMDataTable no FMLConstructionEvent; agora vêm do scan do FML
 * ({@link ModList#getAllScanData()}), e o pack nativo de cada mod é lido da raiz do jar dele.
 * STUB(port): os trajes de vaidade (AchievementSH) no reset/restore voltam com as conquistas.
 */
public class HeroRegistry implements Iterable<Hero>, IRestorableRegistry {
   private final BackupMap<String, Hero> registryObjects = new BackupMap<>();
   private final BackupMap<String, HeroIteration> remaps = new BackupMap<>();
   final Map<String, String> listeners = new HashMap<>();
   private final HeroRegistry.HeroIntMap underlyingIntegerMap = new HeroRegistry.HeroIntMap();
   private final BackupMap<String, String> aliasMap = new BackupMap<>();
   private final BackupMap<String, String> aliasMapLazy = new BackupMap<>();
   private Integer backupNextId;
   private int nextId = -1;

   public int getIDForObject(Hero value) {
      return this.underlyingIntegerMap.getIDForHero(value);
   }

   public String getNameForObject(Hero value) {
      return value != null ? value.getName() : null;
   }

   public Hero getObjectById(int id) {
      return this.underlyingIntegerMap.getHeroById(id);
   }

   public Hero getObject(String key) {
      return this.registryObjects.get(this.namespace(key));
   }

   public boolean containsId(int id) {
      return this.underlyingIntegerMap.containsId(id);
   }

   public boolean containsKey(String key) {
      return this.registryObjects.containsKey(this.namespace(key));
   }

   public boolean containsValue(Hero value) {
      return this.registryObjects.values().contains(value);
   }

   public Set<String> getKeys() {
      return this.registryObjects.keySet();
   }

   public int size() {
      return this.registryObjects.size();
   }

   public ImmutableSet<Hero> getValues() {
      return ImmutableSet.copyOf(this.registryObjects.values());
   }

   public Set<String> getKeys(Predicate<Hero> p) {
      return this.registryObjects.entrySet().stream().filter(e -> p.test(e.getValue())).map(Entry::getKey).collect(Collectors.toSet());
   }

   public ImmutableSet<String> getAliases() {
      return ImmutableSet.copyOf(this.aliasMapLazy.keySet());
   }

   @Override
   public synchronized Iterator<Hero> iterator() {
      return this.underlyingIntegerMap.iterator();
   }

   public String namespace(String key) {
      if (key.startsWith("#")) {
         String s = "";
         if (key.indexOf('/') != -1) {
            int i = key.lastIndexOf('/');
            s = key.substring(i, key.length());
            key = key.substring(0, i);
         }

         return (key.indexOf(':') == -1 ? this.aliasMapLazy : this.aliasMap).getOrDefault(key.substring(1), key) + s;
      } else {
         return FiskHeroes.namespace(key);
      }
   }

   public String getRemap(String key) {
      String var3 = FiskHeroes.namespace(key);
      HeroIteration iter = this.remaps.get(var3);
      if (iter == null && !HeroIteration.REGISTRY.isEmpty() && var3.indexOf(47) != -1 && HeroIteration.get(var3) == null) {
         return var3.substring(0, var3.indexOf(47));
      } else {
         return iter != null ? iter.getName() : var3;
      }
   }

   /** Port: substitui o construct(FMLConstructionEvent) do original. */
   private void scanSuppliers() {
      if (this.listeners.isEmpty() && ModList.get() != null) {
         String desc = Type.getType(HeroSupplier.class).getDescriptor();
         for (ModFileScanData scan : ModList.get().getAllScanData()) {
            for (ModFileScanData.AnnotationData data : scan.getAnnotations()) {
               if (data.targetType() == ElementType.TYPE && data.annotationType().getDescriptor().equals(desc)) {
                  this.listeners.put(String.valueOf(data.annotationData().get("value")), data.clazz().getClassName());
               }
            }
         }
      }
   }

   public int reloadNatives(ReloadContainer reload) throws HeroPackException {
      this.scanSuppliers();
      String domain = null;
      int packCount = 0;

      try {
         Comparator<Entry<String, String>> c = Comparator.comparing(t -> "fiskheroes".equals(t.getKey()));

         for (Entry<String, String> e : this.listeners.entrySet().stream().sorted(c.reversed()).collect(Collectors.toList())) {
            domain = e.getKey();
            IModFileInfo file = ModList.get().getModFileById(domain);
            if (file != null) {
               Class<?> mainClass = Class.forName(e.getValue());
               HeroSupplier supplier = mainClass.getAnnotation(HeroSupplier.class);
               Constructor<? extends HeroPack> constr = supplier.packClass().getConstructor(Path.class, boolean.class, HeroPackDomainFilter.class);
               HeroPack pack = constr.newInstance(file.getFile().getSecureJar().getRootPath(), false, HeroPackDomainFilter.filterAllOrIgnore(domain));
               pack.reload(null, reload);
               if (pack.getHeroes() == null) {
                  throw new IllegalStateException("HeroSuppliers must specify at least one hero!");
               }

               for (Field field : mainClass.getFields()) {
                  if (field.getType() == Hero.class) {
                     ResourceLocation key = ResourceLocation.fromNamespaceAndPath(domain, field.getName());
                     Hero hero;
                     if ((hero = pack.getHeroes().get(key)) != null) {
                        field.set(null, hero);
                        reload.heroes.put(key, hero);
                     }
                  }
               }

               reload.inject(pack);
               packCount++;
            }
         }

         return packCount;
      } catch (Exception var18) {
         throw new HeroPackException(String.format("Failed to register native heroes for domain %s", domain), var18);
      }
   }

   @Override
   public void inject(ReloadContainer reload) {
      reload.heroes.forEach((k, v) -> {
         AugmentSet augments = reload.augments.get(k);
         if (augments != null) {
            v.setAugmentSet(augments);
         }

         HeroPackEngine.INSTANCE.currentDomain = k.getNamespace();
         v.register(k, reload.iterations.get(k));
         this.registryObjects.put(k.toString(), v);
         this.underlyingIntegerMap.put(v, ++this.nextId);
         if (v.getAliases() != null) {
            for (String s : v.getAliases()) {
               this.aliasMapLazy.put(s, k.toString());
               this.aliasMap.put(k.getNamespace() + ":" + s, k.toString());
            }
         }

         // STUB(port): v.setRecipe(reload.fabricatorRecipes.get(k)) volta com o fabricator
      });

      for (Entry<?, ?> e : ((Map<?, ?>)reload.remaps).entrySet()) {
         String key = String.valueOf(e.getKey());
         HeroIteration value;
         if (!key.isEmpty() && (value = HeroIteration.lookup(String.valueOf(e.getValue()))) != null) {
            this.remaps.put(key, value);
            HeroPackEngine.LOGGER.info("Injecting Hero remap: {} -> {}", key, value.getName());
         }
      }
   }

   @Override
   public void reset() {
      for (DeferredItem<ItemHeroArmor> item : ModItems.heroArmor) {
         item.get().registry.reset();
      }

      this.registryObjects.reset();
      HeroIteration.REGISTRY.reset();
      HeroIteration.ID_REGISTRY.reset();
      this.underlyingIntegerMap.reset();
      this.aliasMapLazy.reset();
      this.aliasMap.reset();
      this.backupNextId = this.nextId;
      this.nextId = -1;
      this.remaps.reset();
   }

   @Override
   public void restore() {
      if (this.backupNextId != null) {
         this.registryObjects.restore();
         HeroIteration.REGISTRY.restore();
         HeroIteration.ID_REGISTRY.restore();
         this.underlyingIntegerMap.restore();
         this.aliasMapLazy.restore();
         this.aliasMap.restore();
         this.remaps.restore();
         this.nextId = this.backupNextId;

         for (DeferredItem<ItemHeroArmor> item : ModItems.heroArmor) {
            item.get().registry.restore();
         }
      }
   }

   public static class HeroIntMap implements Iterable<Hero> {
      protected BackupMap<Hero, Integer> map = new BackupMap<>(128);
      protected BackupList<Hero> list = new BackupList<>();

      private void reset() {
         this.map.reset();
         this.list.reset();
      }

      private boolean restore() {
         boolean flag = this.map.restore();
         return this.list.restore() && flag;
      }

      public void put(Hero hero, int id) {
         this.map.put(hero, Integer.valueOf(id));

         while (this.list.size() <= id) {
            this.list.add(null);
         }

         this.list.set(id, hero);
      }

      public int getIDForHero(Hero hero) {
         Integer id = this.map.get(hero);
         return id == null ? -1 : id;
      }

      public Hero getHeroById(int id) {
         return id >= 0 && id < this.list.size() ? this.list.get(id) : null;
      }

      @Override
      public synchronized Iterator<Hero> iterator() {
         return this.list.stream().filter(Objects::nonNull).iterator();
      }

      public boolean containsId(int id) {
         return this.getHeroById(id) != null;
      }
   }
}
