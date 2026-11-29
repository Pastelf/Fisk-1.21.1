package com.fiskmods.heroes.pack;

import com.fiskmods.heroes.client.pack.json.JsonTypeDeserializer;
import com.fiskmods.heroes.util.FileHelper;
import com.google.common.base.Preconditions;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.function.Function;
import java.util.regex.Pattern;
import net.minecraft.resources.ResourceLocation;

public class HeroPackObjectLoader<T> implements IHeroPackObjectLoader {
   private final Class<T> typeClass;
   private final String typeName;
   private final String directory;
   private final byte resourceIndex;
   private final Gson gson;
   private final Pattern pattern;
   private final Function<IHeroPack, Map<ResourceLocation, T>> resourceMap;

   public HeroPackObjectLoader(
      Class<T> type, JsonTypeDeserializer<T> adapter, String name, String dir, byte index, Function<IHeroPack, Map<ResourceLocation, T>> map
   ) {
      this.typeClass = type;
      this.typeName = name;
      this.directory = "data/" + dir + "/";
      this.resourceIndex = index;
      this.resourceMap = map;
      this.gson = new GsonBuilder().registerTypeAdapter(type, adapter).create();
      this.pattern = this.createPattern();
   }

   @Override
   public Pattern getPattern() {
      return this.pattern;
   }

   @Override
   public String fileExtension() {
      return "json";
   }

   @Override
   public String directory() {
      return this.directory;
   }

   @Override
   public String name() {
      return this.typeName;
   }

   @Override
   public byte index() {
      return this.resourceIndex;
   }

   @Override
   public void load(IHeroPack pack, ReloadContainer reload, ResourceLocation id, String raw) throws Exception {
      this.resourceMap.apply(pack).put(id, (T)Preconditions.checkNotNull(this.gson.fromJson(raw, this.typeClass)));
   }

   @Override
   public void load(IHeroPack pack, ReloadContainer reload, ResourceLocation id, Callable<InputStream> input, AbstractHeroPackSerializer serializer) throws Exception {
      try {
         if (serializer != null) {
            serializer.putData(this.resourceIndex, id, FileHelper.readLines(new BufferedReader(new InputStreamReader(input.call()))));
         }

         HeroPackEngine.getNavigator().push(id.toString());
         this.resourceMap.apply(pack).put(id, (T)Preconditions.checkNotNull(this.gson.fromJson(new InputStreamReader(input.call()), this.typeClass)));
      } finally {
         HeroPackEngine.getNavigator().back();
      }
   }
}
