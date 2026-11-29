package com.fiskmods.heroes.pack;

import com.fiskmods.heroes.common.data.IDynamic;
import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.common.hero.power.Power;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.augment.AugmentSet;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;
import net.minecraft.resources.ResourceLocation;

/**
 * Tudo o que um reload de heropacks junta antes de injetar nos registros.
 * STUB(port): por enquanto heróis, poderes, augments, iterações, remaps e as DataVars dinâmicas; heróis, poderes e o resto entram na camada 6.
 */
public class ReloadContainer {
   public final Map<ResourceLocation, Hero> heroes = new LinkedHashMap<>();
   public final Map<ResourceLocation, Power> powers = new HashMap<>();
   public final Map<ResourceLocation, AugmentSet> augments = new HashMap<>();
   public final Map<ResourceLocation, Map<String, HeroIteration.Candidate>> iterations = new HashMap<>();
   public final Map<String, DataVar> dataVars = new TreeMap<>();
   public final Map<?, ?> remaps = new HashMap<>();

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
}
