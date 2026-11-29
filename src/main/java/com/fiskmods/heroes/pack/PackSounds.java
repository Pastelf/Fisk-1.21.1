package com.fiskmods.heroes.pack;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.resources.ResourceLocation;

public class PackSounds {
   public final String domain;
   public final SoundRepository repository;
   public final Map<ResourceLocation, SoundRange> range;

   public PackSounds(String domain, SoundRepository repository, Map<ResourceLocation, SoundRange> range) {
      this.domain = domain;
      this.repository = repository;
      this.range = range;
   }

   public PackSounds(String domain, Map map) {
      this.domain = domain;
      this.range = new HashMap<>();
      Object repo = map.get("download");
      Object obj = map.get("range");
      this.repository = repo instanceof Map ? new SoundRepository((Map)repo) : null;
      if (obj instanceof Map) {
         for (Entry<?, ?> e : ((Map<?, ?>)obj).entrySet()) {
            SoundRange r = SoundRange.read(e.getValue());
            if (r != null) {
               this.range.put(ResourceLocation.fromNamespaceAndPath(domain, String.valueOf(e.getKey())), r);
            }
         }
      }
   }
}
