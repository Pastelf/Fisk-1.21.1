package com.fiskmods.heroes.client.pack.js;

import com.fiskmods.heroes.client.pack.js.hero.StubResource;
import com.fiskmods.heroes.client.pack.json.hero.ResourceMap;
import com.fiskmods.heroes.client.pack.json.hero.ResourceVar;
import com.fiskmods.heroes.mapper.Accessor;
import com.fiskmods.heroes.pack.js.JSClass;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import javax.script.ScriptException;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceProvider;

/**
 * Base dos renderers em JS: texturas (loadTextures), extend e os recursos criados no init().
 * STUB(port): os recursos (ResourceType: animações, modelos, formas, partículas, rastros...) ainda não existem; o
 * createResource devolve um {@link StubResource}. Por isso as listas de init/load/tick estão vazias por enquanto.
 */
public abstract class JSRendererClass<T extends JSRendererClass<T>> extends JSClass<T> {
   private static final List<String> RESOURCE_TYPES = List.of(
      "ANIMATION", "ANIMATION_EVENT", "MODEL", "TRAIL", "PARTICLE_EMITTER", "BEAM_RENDERER", "BEAM_CONSTELLATION", "ICON", "PARTICLE_CLOUD", "SHAPE",
      "MESH", "CAPE_PHYSICS"
   );
   protected final ResourceMap resources = new ResourceMap(this.getTextureDir());
   protected List<Object> initQueue = new ArrayList<>();
   protected List<Object> loadQueue = new ArrayList<>();
   protected List<Object> tickables = new ArrayList<>();

   protected JSRendererClass(ResourceProvider manager, String s, T parent) throws ScriptException {
      super(manager, s, parent);
   }

   /** Port: as texturas carregam sozinhas na 1.21; aqui só sai o que ainda não é lido (texturas compostas). */
   protected void load(ResourceProvider manager) throws IOException {
      this.resources.load();
      this.loadQueue = null;
   }

   protected abstract String getTextureDir();

   @Override
   protected void onInit() {
      this.initQueue = null;
   }

   @Override
   protected void bindFunctions(ResourceProvider manager, String s, T root) {
      super.bindFunctions(manager, s, root);
      this.script.bind("loadTextures", (Consumer<Map<String, String>>)root::loadTextures);
      this.script.bind("extend", (Consumer<String>)path -> this.extend(manager, path, root));
   }

   @Accessor.ForceInclude
   @Accessor.ParamNames({"path"})
   @Accessor.ParamDescs({"The namespaced path to the parent renderer file"})
   @Accessor.Desc("Extends a specified renderer file. By extending a file, you \"insert the code\" of it into your own, letting you refer to and override its functions. Extending a renderer does however not let you access any of its global variables.\n\nCan only be invoked in global scope.")
   private void extend(String path) {
   }

   private void extend(ResourceProvider manager, String path, T root) {
      this.assertEval("extend");
      this.assertPreInit("extend");

      try {
         this.parent = this.getReader().readInternal(manager, ResourceLocation.parse(path), root);
      } catch (IOException | ScriptException | NoSuchMethodException e) {
         throw new RuntimeException(e);
      }
   }

   @Accessor.ForceInclude
   @Accessor.ParamNames({"path"})
   @Accessor.ParamDescs({"The namespaced path to the external file"})
   @Accessor.Desc("Implements a specified external file in the same directory. By implementing an external file, you gain access to an instance of it, letting you refer to its functions and global variables. You cannot override the functions of an implemented external file.\n\nCan only be invoked in global scope.")
   private void implement(String path) {
   }

   @Accessor.ForceInclude
   @Accessor.ParamNames({"map"})
   @Accessor.ParamDescs({"The map of textures to load"})
   @Accessor.Desc("Loads a key-value map of texture paths to be used elsewhere in the renderer.\n\nCan only be invoked in global scope.")
   protected void loadTextures(Map<String, String> map) {
      this.assertEval("loadTextures");
      this.assertPreInit("loadTextures");
      map.forEach((k, v) -> this.resources.put(k, new ResourceVar(v, this.getTextureDir())));
   }

   @Accessor.ParamNames({"type", "key"})
   @Accessor.ParamDescs({"The resource type of the resource to be created", "The namespaced path for the resource to load"})
   @Accessor.Desc("Creates and loads a new resource object of the specified type, from the specified path.\n\nCan only be invoked during the init() phase.")
   public Object createResource(String type, String key) {
      this.assertInit("createResource");
      if (!RESOURCE_TYPES.contains(type)) {
         throw new IllegalArgumentException(String.format("Unknown resource type '%s'", type));
      }

      // STUB(port): ResourceType.valueOf(type).factory.apply(key), com init, load e tick (Fase 5).
      return new StubResource(type, key);
   }

   @Accessor.ParamNames({"resource"})
   @Accessor.ParamDescs({"The resource object to be unbound"})
   @Accessor.Desc("Unbinds and unloads a prior created resource object.\n\nCan only be invoked during the init() phase.")
   public void unbindResource(Object resource) {
      this.assertInit("unbindResource");
      this.initQueue.remove(resource);
      this.loadQueue.remove(resource);
      this.tickables.remove(resource);
   }
}
