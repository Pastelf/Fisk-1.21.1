package com.fiskmods.heroes.pack;

import com.fiskmods.heroes.common.data.IDynamic;
import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.augment.AugmentSet;
import com.fiskmods.heroes.common.hero.power.Power;
import com.fiskmods.heroes.pack.exception.HeroPackDuplicateException;
import com.fiskmods.heroes.pack.js.ExternalFileMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;
import java.util.function.Function;
import net.minecraft.resources.ResourceLocation;

/**
 * Tudo o que um reload de heropacks junta antes de injetar nos registros.
 * STUB(port): sem os nós/receitas do fabricator e sem os dados do FiskTag por enquanto.
 */
@SuppressWarnings({"rawtypes", "unchecked"})
public class ReloadContainer implements IHeroPack {
   public final Map<String, PackReference> packs = new HashMap<>();
   public final ExternalFileMap externals = new ExternalFileMap();
   public final Map<ResourceLocation, Hero> heroes = new LinkedHashMap<>();
   public final Map<ResourceLocation, Power> powers = new HashMap<>();
   public final Map<ResourceLocation, AugmentSet> augments = new HashMap<>();
   public final Map<ResourceLocation, Map<String, HeroIteration.Candidate>> iterations = new HashMap<>();
   public final Map<String, DataVar> dataVars = new TreeMap<>();
   public final Map<String, PackSounds> sounds = new HashMap<>();
   public final Map remaps = new HashMap();

   public void inject(HeroPack pack) throws HeroPackDuplicateException {
      this.packs.put(pack.getDomain(), new PackReference(pack));
      this.process(pack, IHeroPack::getAugments);
      this.process(pack, IHeroPack::getPowers);
      if (pack.getRemaps() != null) {
         this.remaps.putAll(pack.getRemaps());
      }

      if (pack.getSounds() != null) {
         this.sounds.put(pack.getDomain(), pack.getSounds());
      }

      this.processIterations(pack.getAlts(), pack.getDomain());
      this.processDataVars(pack.getDataVars(), pack.getDomain());
   }

   private <T> void process(HeroPack pack, Function<IHeroPack, Map<ResourceLocation, T>> func) {
      Map<ResourceLocation, T> values = func.apply(pack);
      if (values != null) {
         func.apply(this).putAll(values);
      }
   }

   public void processIterations(Map<?, ?> map, String domain) {
      if (map != null) {
         for (Entry e : map.entrySet()) {
            if (e.getValue() instanceof Map) {
               ResourceLocation id = ResourceLocation.parse(String.valueOf(e.getKey()));
               Map<?, ?> alts = (Map<?, ?>)e.getValue();

               for (Entry alt : alts.entrySet()) {
                  String key = String.valueOf(alt.getKey());
                  HeroIteration.Candidate candidate = HeroIteration.Candidate.parse(domain, id, key, alt.getValue());
                  if (candidate != null) {
                     this.iterations.computeIfAbsent(id, k -> new TreeMap<>()).put(key, candidate);
                  }
               }
            }
         }
      }
   }

   public void processDataVars(Map<?, ?> map, String domain) {
      if (map != null) {
         for (Entry<?, ?> e : map.entrySet()) {
            String key = String.valueOf(e.getKey());
            if (!key.isEmpty()) {
               ResourceLocation id = ResourceLocation.fromNamespaceAndPath(domain, "dyn/" + key);
               this.dataVars.put(id.toString(), IDynamic.parse(id, e.getValue()));
            }
         }
      }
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
}
