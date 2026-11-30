package com.fiskmods.heroes.pack.js;

import com.fiskmods.heroes.util.FileHelper;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.util.HashMap;
import java.util.Map;
import javax.script.Bindings;
import javax.script.ScriptException;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceProvider;

public class JSClassReader<T extends JSClass<T>> {
   final Map<ResourceLocation, String> cache = new HashMap<>();
   final Map<ResourceLocation, Bindings> global = new HashMap<>();
   private final JSClassReader.Constructor<T> constructor;
   private final String classDir;

   public JSClassReader(JSClassReader.Constructor<T> func, String dir) {
      this.constructor = func;
      this.classDir = dir;
   }

   public void clearCache() {
      this.cache.clear();
      this.global.clear();
   }

   public T read(ResourceProvider manager, ResourceLocation location, String name) throws IOException, ScriptException, NoSuchMethodException {
      T t = this.readInternal(manager, location, null);
      t.init(name);
      return t;
   }

   public T readInternal(ResourceProvider manager, ResourceLocation location, T parent) throws IOException, ScriptException, NoSuchMethodException {
      String s;
      if (this.cache.containsKey(location)) {
         s = this.cache.get(location);
      } else {
         // Port: o original convertia as arrow functions aqui; o JSExecutor.compile do port já converte.
         try (BufferedReader reader = new BufferedReader(this.getReader(manager, location))) {
            s = FileHelper.readLines(reader);
         }
         this.cache.put(location, s);
      }

      T t = this.constructor.construct(manager, s, parent);
      t.eval();
      return t;
   }

   /** Port: lança FileNotFoundException quando o arquivo não existe, como o getResource do 1.7.10. */
   protected Reader getReader(ResourceProvider manager, ResourceLocation location) throws IOException {
      return manager.openAsReader(ResourceLocation.fromNamespaceAndPath(location.getNamespace(), this.classDir + location.getPath() + ".js"));
   }

   public interface Constructor<T> {
      T construct(ResourceProvider manager, String s, T parent) throws ScriptException, NoSuchMethodException, IOException;
   }
}
