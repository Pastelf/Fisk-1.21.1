package com.fiskmods.heroes.pack.js;

import com.fiskmods.heroes.pack.accessor.PackLoader;
import java.io.IOException;
import java.io.Reader;
import java.util.function.Function;
import javax.script.Bindings;
import javax.script.ScriptException;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceProvider;

/**
 * Base dos arquivos JS "com classe" (renderers de herói): um script com init(objeto), que pode estender outro
 * (extend) e implementar externos (implement).
 * Port: o IResourceManager do 1.7.10 vira o ResourceProvider da 1.21 (o ResourceManager do cliente é um).
 */
public abstract class JSClass<T extends JSClass<T>> {
   protected final JSScript script;
   protected T parent;
   private JSClass.Phase phase = JSClass.Phase.PRE_INIT;
   private boolean hasEval;

   @SuppressWarnings("unchecked")
   protected JSClass(ResourceProvider manager, String s, T parent) throws ScriptException {
      T root = (T)(parent != null ? parent : this);
      this.script = JSScript.compile(s).requireBindings();
      this.bindFunctions(manager, s, root);
   }

   protected abstract JSClassReader<T> getReader();

   protected abstract void onInit();

   protected void bindFunctions(ResourceProvider manager, String s, T root) {
      this.script.bind(PackLoader.class.getSimpleName(), PackLoader.INSTANCE);
      this.script.bind("implement", (Function<String, Bindings>)path -> root.implement(manager, path));
   }

   protected void inheritBindings(String registryName) {
      if (this.parent != null) {
         Bindings b = JSExecutor.copyBindings(this.parent.script.bindings);
         b.forEach((k, v) -> {
            if (!k.equals("parent") && this.script.bindings.containsKey(k)) {
               this.parent.script.bindings.put(k, this.script.bindings.get(k));
            }
         });
         this.script.bind("parent", b);
         this.script.bind("$SUIT_NAME", registryName);
         this.parent.inheritBindings(registryName);
         this.parent.script.bindings.forEach((k, v) -> {
            if (!this.script.bindings.containsKey(k)) {
               this.script.bindings.put(k, v);
            }
         });
      }
   }

   protected void eval() throws ScriptException {
      if (!this.hasEval) {
         this.script.eval();
         this.hasEval = true;
      }
   }

   protected final void init(String registryName) throws NoSuchMethodException, ScriptException {
      if (this.phase == JSClass.Phase.PRE_INIT) {
         this.inheritBindings(registryName);
         this.phase = JSClass.Phase.INIT;
         this.script.invoke("init", this);
         this.onInit();
         this.phase = JSClass.Phase.POST_INIT;
      }
   }

   protected final void assertEval(String s) {
      if (this.hasEval) {
         throw new IllegalStateException(s + "() cannot be invoked for inherited files!");
      }
   }

   protected final void assertPreInit(String s) {
      if (this.phase != JSClass.Phase.PRE_INIT) {
         throw new IllegalStateException(s + "() cannot be invoked dynamically!");
      }
   }

   protected final void assertInit(String s) {
      if (this.phase != JSClass.Phase.INIT) {
         throw new IllegalStateException(s + "() cannot be invoked outside of init()!");
      }
   }

   protected Bindings implement(ResourceProvider manager, String path) {
      this.assertEval("implement");
      this.assertPreInit("implement");
      ResourceLocation location = ResourceLocation.parse(path);
      JSClassReader<?> r = this.getReader();
      if (r.global.containsKey(location)) {
         return r.global.get(location);
      } else {
         try (Reader reader = r.getReader(manager, location)) {
            JSScript external = JSScript.compile(reader).requireBindings();
            external.eval();
            r.global.put(location, external.bindings);
            return external.bindings;
         } catch (ScriptException | IOException e) {
            throw new RuntimeException(e);
         }
      }
   }

   private static enum Phase {
      PRE_INIT,
      INIT,
      POST_INIT;
   }
}
