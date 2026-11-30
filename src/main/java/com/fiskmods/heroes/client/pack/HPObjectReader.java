package com.fiskmods.heroes.client.pack;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceProvider;

/** Lê e guarda em cache os objetos de um tipo de arquivo dos heropacks (feixes, formas...), pelo caminho na pasta do tipo. */
public abstract class HPObjectReader<T extends IHPObject<T>> {
   private static final List<Map<ResourceLocation, ?>> CACHE_LIST = new ArrayList<>();
   private final Map<ResourceLocation, T> cache = new HashMap<>();
   protected final String typeName;
   protected final String fileDir;
   private boolean disableCaching;

   public HPObjectReader(String name, String dir) {
      this.typeName = name;
      this.fileDir = dir;
      CACHE_LIST.add(this.cache);
   }

   public HPObjectReader<T> disableCaching() {
      this.disableCaching = true;
      return this;
   }

   public void clearCache() {
      this.cache.clear();
   }

   public static void clearAllCaches() {
      CACHE_LIST.forEach(Map::clear);
   }

   public T read(ResourceProvider manager, ResourceLocation location) throws IOException {
      T obj = this.readInternal(manager, location);
      obj.postInit(manager);
      return obj;
   }

   public T read(ResourceProvider manager, Reader reader, ResourceLocation location) throws IOException {
      if (!this.disableCaching && this.cache.containsKey(location)) {
         return this.cache.get(location);
      } else {
         T obj = this.readInternal(manager, reader, location);
         obj.postInit(manager);
         return obj;
      }
   }

   protected T readInternal(ResourceProvider manager, ResourceLocation location) throws IOException {
      if (!this.disableCaching && this.cache.containsKey(location)) {
         return this.cache.get(location);
      } else {
         ResourceLocation path = location.withPath(this.fileDir + location.getPath() + "." + this.getFileType());
         try (Reader reader = new InputStreamReader(manager.open(path), StandardCharsets.UTF_8)) {
            return this.readInternal(manager, reader, location);
         }
      }
   }

   protected T readInternal(ResourceProvider manager, Reader reader, ResourceLocation location) throws IOException {
      T obj = null;

      try {
         obj = this.constructObj(manager, reader, location);
      } catch (Exception e) {
         throw new IOException(String.format("Failed to load %s '%s.%s'", this.typeName, location, this.getFileType()), e);
      }

      this.onInit(manager, obj);
      if (location != null) {
         this.cache.put(location, obj);
      }

      return obj;
   }

   protected abstract String getFileType();

   protected abstract T constructObj(ResourceProvider manager, Reader reader, ResourceLocation location) throws Exception;

   protected void onInit(ResourceProvider manager, T obj) throws IOException {
      obj.init(manager);
   }
}
