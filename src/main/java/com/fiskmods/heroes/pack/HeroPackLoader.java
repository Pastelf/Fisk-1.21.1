package com.fiskmods.heroes.pack;

import com.fiskmods.heroes.common.BackupMap;
import com.fiskmods.heroes.common.damage.type.DamageTypeRegistry;
import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.PowerRegistry;
import com.fiskmods.heroes.pack.exception.HeroPackDuplicateException;
import com.fiskmods.heroes.pack.exception.HeroPackException;
import com.fiskmods.heroes.pack.exception.HeroPackVersionException;
import com.fiskmods.heroes.util.function.Conditional;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.stream.Stream;

/**
 * Carrega os heropacks: os "nativos" (o do próprio mod e de outros mods com @HeroSupplier) e os da pasta fiskheroes/.
 * STUB(port): marketplace, filtro de abas criativas, sync dos packs com o servidor e os registros do fabricator/FiskTag.
 */
public enum HeroPackLoader {
   INSTANCE;

   public static final Object FILE_LOCK = new Object();
   private static final Object RELOAD_LOCK = new Object();
   private final BackupMap<String, PackReference> packs = new BackupMap<>();
   private final BackupMap<String, PackSounds> packSounds = new BackupMap<>();
   private final List<Runnable> postInit = new ArrayList<>();
   private final List<IRestorableRegistry> registries = new LinkedList<>();
   private boolean reloading;

   private HeroPackLoader() {
      this.registries.add(DamageTypeRegistry.INSTANCE);
      this.registries.add(PowerRegistry.INSTANCE);
      this.registries.add(Hero.REGISTRY);
      this.registries.add(DataVar.REGISTRY);
   }

   public static boolean isReloading() {
      return INSTANCE.reloading;
   }

   public static Conditional loaded() {
      return new Conditional() {
         @Override
         public void ifPresent(Runnable action, Runnable orElse) {
            synchronized (HeroPackLoader.RELOAD_LOCK) {
               (HeroPackLoader.INSTANCE.reloading ? orElse : action).run();
            }
         }

         @Override
         public <T> Optional<T> get(Supplier<T> value) {
            synchronized (HeroPackLoader.RELOAD_LOCK) {
               return HeroPackLoader.INSTANCE.reloading ? Optional.empty() : Optional.ofNullable(value.get());
            }
         }
      };
   }

   public Collection<PackReference> getPacks() {
      return this.packs.values();
   }

   public int getVisiblePacks() {
      return (int)this.packs.values().stream().filter(t -> !t.hidden).count();
   }

   public PackReference getPack(String domain) {
      return this.packs.get(domain);
   }

   public Collection<PackSounds> getSounds() {
      return this.packSounds.values();
   }

   public PackSounds getSounds(String domain) {
      return this.packSounds.get(domain);
   }

   public void postInit(Runnable r) {
      this.postInit.add(r);
   }

   private int reloadFromFiles(Path packs, boolean sensitive, AbstractHeroPackSerializer serializer, ReloadContainer reload) throws HeroPackException {
      int packCount = 0;
      try {
         if (packs == null) {
            return 0;
         }
         Files.createDirectories(packs);
      } catch (IOException e) {
         throw new HeroPackException("Failed to create HeroPack directory: " + packs, e);
      }

      List<Path> files;
      try (Stream<Path> list = Files.list(packs)) {
         files = list.filter(HeroPackInfo::isPackFile).sorted(Comparator.naturalOrder()).toList();
      } catch (IOException e) {
         throw new HeroPackException("Failed to list HeroPack directory: " + packs, e);
      }

      for (Path file : files) {
         String fileName = file.getFileName().toString();
         try {
            HeroPackInfo info = new HeroPackInfo(file);
            if (info.isValid()) {
               HeroPackEngine.LOGGER.info("Discovered {}", fileName);
            }

            if (info.discover(null)) {
               if (reload.packs.containsKey(info.getDomain())) {
                  String other = reload.packs.values().stream().filter(t -> t.domain.equals(info.domain)).map(t -> t.fileName).findAny().orElse(null);
                  throw new HeroPackDuplicateException("Duplicate heropack domain: " + info.domain + " - " + fileName + ", " + other, info.domain, fileName, other);
               }

               HeroPack pack = new HeroPack(file, false, HeroPackDomainFilter.filterDataOrWarn(info.getDomain()));
               HeroPackEngine.LOGGER.info("Loading {}...", fileName);
               if (pack.reload(serializer, reload)) {
                  if (pack.getHeroes() != null) {
                     reload.heroes.putAll(pack.getHeroes());
                  }

                  reload.inject(pack);
                  HeroPackEngine.LOGGER.info("Loaded HeroPack {} ({})", pack.getName(), fileName);
                  packCount++;
               }
            }
         } catch (HeroPackDuplicateException | HeroPackVersionException e) {
            if (sensitive) {
               throw e;
            }
            HeroPackEngine.LOGGER.error("HeroPack {} was not loaded", fileName, e); // STUB(port): mensagem no chat do cliente
         } catch (Exception e) {
            if (sensitive) {
               throw new HeroPackException(String.format("HeroPack %s failed to read properly", fileName), e);
            }

            HeroPackEngine.warnWithPath2(fileName, "HeroPack {} failed to read properly, it will be ignored", fileName);
            HeroPackEngine.LOGGER.error("HeroPack {} failed to read properly", fileName, e);
         }
      }

      return packCount;
   }

   public int reload(Path packs, boolean sensitive, AbstractHeroPackSerializer serializer) throws HeroPackException {
      HeroPackEngine.LOGGER.info("Reloading HeroPacks...");

      try {
         ReloadContainer reload = new ReloadContainer();
         this.reset();
         int packCount = Hero.REGISTRY.reloadNatives(reload);
         HeroPackEngine.LOGGER.info("Searching local files...");
         packCount += this.reloadFromFiles(packs, sensitive, serializer, reload);
         // STUB(port): reloadFromMarketplace
         this.finalize(reload);
         HeroPackEngine.LOGGER.info("Successfully loaded {} HeroPack(s)! ({} heroes and {} powers)", packCount, Hero.REGISTRY.size(), PowerRegistry.size());
         return packCount;
      } catch (Exception e) {
         this.restore();
         HeroPackEngine.LOGGER.error("Loading HeroPacks FAILED!");
         throw e;
      }
   }

   private void finalize(ReloadContainer reload) {
      synchronized (RELOAD_LOCK) {
         this.injectPackRefs(reload.packs.values());
         this.registries.forEach(t -> t.inject(reload));
         this.reloading = false;
         this.packSounds.putAll(reload.sounds);
         this.postInit.forEach(Runnable::run);
         this.postInit.clear();
         // STUB(port): HeroPackEngine.INSTANCE.injectSounds(reload.sounds)
      }
   }

   private void injectPackRefs(Collection<PackReference> collection) {
      Comparator<PackReference> c = Comparator.comparing(t -> !"fiskheroes".equals(t.domain));
      PackReference[] refs = collection.stream().sorted(c.thenComparing(Comparator.comparing(t -> t.name))).toArray(PackReference[]::new);
      int n = 0;

      for (PackReference ref : refs) {
         if (!this.packs.containsKey(ref.domain)) {
            if (!ref.hidden) {
               ref.pageNum = ++n;
            }

            this.packs.put(ref.domain, ref);
         }
      }
      // STUB(port): PackReference.Filter (filtro das abas criativas) e o tracker do marketplace
   }

   private void reset() {
      synchronized (RELOAD_LOCK) {
         this.reloading = true;
         this.packs.reset();
         this.packSounds.reset();
         this.registries.forEach(IRestorableRegistry::reset);
      }
   }

   private void restore() {
      synchronized (RELOAD_LOCK) {
         this.packs.restore();
         this.packSounds.restore();
         this.registries.forEach(IRestorableRegistry::restore);
         this.reloading = false;
      }
   }
}
