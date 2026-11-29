package com.fiskmods.heroes.pack;

import com.fiskmods.heroes.common.damage.type.DamageTypeRegistry;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.augment.AugmentSet;
import com.fiskmods.heroes.common.hero.power.Power;
import com.fiskmods.heroes.pack.exception.HeroPackException;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import net.minecraft.resources.ResourceLocation;

/**
 * Um heropack carregado (do jar do mod ou da pasta fiskheroes/).
 * Port: a descoberta percorre os arquivos de um Path raiz (ver {@link HeroPackInfo}); o caminho relativo de cada
 * arquivo ("assets/dominio/data/heroes/x.js") passa pelos mesmos padrões dos loaders do original.
 * STUB(port): marketplace, watermark na GUI e a coleta de assets para o sync com o servidor.
 */
public class HeroPack extends HeroPackInfo implements IHeroPack {
   static final Gson GSON = new GsonBuilder().disableHtmlEscaping().create();
   private static final Pattern PATTERN_ANY_DOMAIN = Pattern.compile("^assets\\/(.+?)(?:|\\/.+)$");
   private static final Predicate<String> PRED_ANY_DATA;
   private final boolean marketplace;
   private final HeroPackDomainFilter domainFilter;
   private String watermark;
   private PackSounds sounds;
   private Map<?, ?> alts;
   private Map<?, ?> remaps;
   private Map<?, ?> dataVars;
   private Map<ResourceLocation, Hero> heroes;
   private Map<ResourceLocation, AugmentSet> augments;
   private Map<ResourceLocation, Power> powers;
   private AbstractHeroPackSerializer serializer;

   public HeroPack(Path file, boolean marketplace, HeroPackDomainFilter domainFilter) {
      super(file);
      this.marketplace = marketplace;
      this.domainFilter = domainFilter;
   }

   public boolean isMarketplace() {
      return this.marketplace;
   }

   public boolean isHidden() {
      return false;
   }

   public String getWatermark() {
      return this.watermark;
   }

   public PackSounds getSounds() {
      return this.sounds;
   }

   public Map<?, ?> getAlts() {
      return this.alts;
   }

   public Map<?, ?> getRemaps() {
      return this.remaps;
   }

   public Map<?, ?> getDataVars() {
      return this.dataVars;
   }

   @Override
   public Map<ResourceLocation, Hero> getHeroes() {
      return this.heroes;
   }

   @Override
   public Map<ResourceLocation, AugmentSet> getAugments() {
      return this.augments;
   }

   @Override
   public Map<ResourceLocation, Power> getPowers() {
      return this.powers;
   }

   public boolean reload(AbstractHeroPackSerializer serializer, ReloadContainer reload) throws Exception {
      try {
         reload.externals.backup();
         this.heroes = new HashMap<>();
         this.augments = new HashMap<>();
         this.powers = new HashMap<>();
         this.serializer = serializer;
         if (this.discover(reload)) {
            return true;
         } else {
            this.reset(reload);
            DamageTypeRegistry.INSTANCE.revert();
            return false;
         }
      } catch (Exception e) {
         this.reset(reload);
         throw e;
      }
   }

   private void reset(ReloadContainer reload) {
      HeroPackEngine.INSTANCE.currentDomain = null;
      this.name = null;
      this.domain = null;
      this.watermark = null;
      this.minVersion = null;
      this.heroes = null;
      this.augments = null;
      this.powers = null;
      reload.externals.restore();
      this.alts = null;
      this.remaps = null;
      this.dataVars = null;
      this.sounds = null;
      this.version = 0;
   }

   @Override
   protected void onDiscover(Path root, ReloadContainer reload) throws Exception {
      List<String> entries = new ArrayList<>();
      Path assets = root.resolve("assets");
      if (Files.isDirectory(assets)) {
         try (Stream<Path> walk = Files.walk(assets)) {
            walk.filter(Files::isRegularFile).map(p -> root.relativize(p).toString().replace('\\', '/')).sorted().forEach(entries::add);
         }
      }

      for (IHeroPackObjectLoader loader : AbstractHeroPackSerializer.LOADERS) {
         if (loader != null) {
            HeroPackEngine.getNavigator().push(loader.name());

            for (int i = 0; i < entries.size(); i++) {
               String e = entries.get(i);
               Matcher m = loader.getPattern().matcher(e);
               if (m.matches()) {
                  ResourceLocation id = ResourceLocation.fromNamespaceAndPath(HeroPackEngine.INSTANCE.currentDomain = m.group(1), m.group(2));
                  if (!this.domainFilter.isAllowedData(id.getNamespace())) {
                     this.domainFilter.log(loader, id);
                  } else {
                     try {
                        Path file = root.resolve(e);
                        loader.load(this, reload, id, () -> Files.newInputStream(file), this.serializer);
                        entries.remove(i--);
                     } catch (Exception ex) {
                        throw new HeroPackException("Loading " + loader.name() + " " + id + " failed!", ex);
                     }
                  }
               }
            }

            HeroPackEngine.getNavigator().back();
         }
      }

      for (String name : entries) {
         Matcher m;
         if (PRED_ANY_DATA.test(name) && (m = PATTERN_ANY_DOMAIN.matcher(name)).matches()) {
            String domain = m.group(1);
            if (this.domainFilter.isAllowedData(domain)) {
               this.logNameNotLowercase(domain);
            }
         }
      }
   }

   @Override
   protected void onLoadProperties(Map<?, ?> properties) throws Exception {
      if (properties.containsKey("watermark")) {
         this.watermark = String.valueOf(properties.get("watermark"));
      }

      Object obj = properties.get("alts");
      if (obj instanceof Map) {
         this.alts = (Map<?, ?>)obj;
      }

      obj = properties.get("remap");
      if (obj instanceof Map) {
         this.remaps = (Map<?, ?>)obj;
      }

      obj = properties.get("dataVars");
      if (obj instanceof Map) {
         this.dataVars = (Map<?, ?>)obj;
      }

      obj = properties.get("damageTypes");
      if (obj instanceof Map) {
         DamageTypeRegistry.INSTANCE.process((Map<?, ?>)obj);
      }

      obj = properties.get("sounds");
      if (obj instanceof Map) {
         this.sounds = new PackSounds(this.domain, (Map)obj);
      }

      if (this.serializer != null) {
         this.serializer.putData((byte)0, null, GSON.toJson(properties));
      }
   }

   private void logNameNotLowercase(String s) {
      HeroPackEngine.warn("HeroPack: ignored non-lowercase registration: {} in {}", s, this.fileLocation);
   }

   static {
      Predicate<String> p = t -> false;

      for (IHeroPackObjectLoader loader : AbstractHeroPackSerializer.LOADERS) {
         if (loader != null) {
            p = p.or(loader.getPattern().asPredicate());
         }
      }

      PRED_ANY_DATA = p;
   }
}
