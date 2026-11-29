package com.fiskmods.heroes.pack;

import com.fiskmods.heroes.pack.js.ExternalFile;
import com.fiskmods.heroes.pack.js.ExternalFileMap;
import com.fiskmods.heroes.util.FileHelper;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.function.Function;
import java.util.regex.Pattern;
import net.minecraft.resources.ResourceLocation;

public class HeroPackExtLoader implements IHeroPackObjectLoader {
   private final String typeName;
   private final String directory;
   private final byte resourceIndex;
   private final Pattern pattern;
   private final Function<ExternalFileMap, Map<ResourceLocation, ExternalFile>> resourceMap;

   public HeroPackExtLoader(String name, String dir, byte index, Function<ExternalFileMap, Map<ResourceLocation, ExternalFile>> map) {
      this.typeName = name;
      this.directory = "data/" + dir + "/external/";
      this.resourceIndex = index;
      this.resourceMap = map;
      this.pattern = this.createPattern();
   }

   @Override
   public Pattern getPattern() {
      return this.pattern;
   }

   @Override
   public String fileExtension() {
      return "js";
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
      this.resourceMap.apply(reload.externals).put(id, new ExternalFile(raw));
   }

   @Override
   public void load(IHeroPack pack, ReloadContainer reload, ResourceLocation id, Callable<InputStream> input, AbstractHeroPackSerializer serializer) throws Exception {
      try {
         HeroPackEngine.getNavigator().push(id.toString());
         String raw = FileHelper.readLines(new BufferedReader(new InputStreamReader(input.call())));
         if (serializer != null) {
            serializer.putData(this.index(), id, raw);
         }

         this.load(pack, reload, id, raw);
      } finally {
         HeroPackEngine.getNavigator().back();
      }
   }
}
