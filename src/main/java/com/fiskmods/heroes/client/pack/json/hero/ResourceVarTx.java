package com.fiskmods.heroes.client.pack.json.hero;

import com.fiskmods.heroes.client.SHResourceHandler;
import com.fiskmods.heroes.client.pack.json.IJsonObject;
import com.fiskmods.heroes.client.pack.json.JsonObjectReader;
import com.fiskmods.heroes.client.pack.json.JsonTypeDeserializer;
import com.fiskmods.heroes.pack.JSVarInterpreter;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.gson.GsonBuilder;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

/**
 * Uma textura composta (.tx.json): o caminho tem variáveis ("&lt;TIMER&gt;"), cada uma com um getter em JS que dá o
 * valor a cada desenho (a manopla do Crossbones, a máscara do Homem de Ferro...), e pode ser gerada de outra com
 * operações (TexturePathModifier: o traje do Homem de Ferro abrindo, o Savitar RGB).
 */
public class ResourceVarTx implements IResourceVar, IJsonObject<ResourceVarTx> {
   private static final Map<String, JsonObjectReader<ResourceVarTx>> READERS = new HashMap<>();
   /** Port: era o TextureHelper.MISSING_TEXTURE; o valor direto não carrega classes do cliente. */
   private static final ResourceLocation MISSING_TEXTURE = ResourceLocation.withDefaultNamespace("missingno");
   public final Set<ResourceLocation> resources = new HashSet<>();
   public final String textureDir;
   private final ImmutableMap<String, ResourceVarTx.Getter> getters;
   private final Map<String, Integer> index = new HashMap<>();
   public final TexturePath path;
   private final boolean isDynamic;

   public static JsonObjectReader<ResourceVarTx> getReader(String textureDir) {
      return READERS.computeIfAbsent(textureDir, k -> {
         GsonBuilder factory = new GsonBuilder().registerTypeAdapter(ResourceVarTx.class, new ResourceVarTx.Adapter(textureDir));
         return new JsonObjectReader<>(ResourceVarTx.class, "tx.json texture", textureDir, factory);
      });
   }

   public ResourceVarTx(Function<ResourceVarTx, TexturePath> texture, Map<String, ResourceVarTx.Getter> getters, boolean dynamic, String textureDir) {
      this.getters = ImmutableMap.copyOf(getters);
      this.textureDir = textureDir;
      int i = 0;

      for (ResourceVarTx.Getter getter : getters.values()) {
         this.index.put(getter.name, ++i);
      }

      this.path = texture.apply(this);
      this.isDynamic = dynamic;
   }

   @Override
   public String getParent() {
      return null;
   }

   @Override
   public void inherit(ResourceVarTx parent) throws IOException {
   }

   /** Port: era o load(TextureManager); as texturas geradas de cada combinação de valores são registradas aqui. */
   public void load(ResourceProvider manager) {
      for (Map<String, String> perm : this.generatePermutations()) {
         this.path.load(manager, this, perm);
      }
   }

   /** Port: era o load(TextureManager, ResourceLocation), que também ligava a textura (bindTexture) para carregá-la. */
   void load(ResourceLocation loc) {
      this.resources.add(loc);
   }

   @Override
   public ResourceLocation get(Entity entity, ItemStack stack) {
      if (entity != null) {
         return this.isDynamic ? this.compute(entity, stack) : SHResourceHandler.compute(this, entity, stack);
      } else {
         return MISSING_TEXTURE;
      }
   }

   @Override
   public ImmutableSet<ResourceLocation> getResources() {
      return ImmutableSet.copyOf(this.resources);
   }

   public ResourceLocation compute(Entity entity, ItemStack stack) {
      Object[] args = new Object[this.getters.size()];

      for (ResourceVarTx.Getter getter : this.getters.values()) {
         int i = this.indexOf(getter.name) - 1;
         args[Mth.clamp(i, 0, args.length - 1)] = getter.get(entity, stack);
      }

      return ResourceLocation.parse(this.path.formatPath(args));
   }

   public List<Map<String, String>> generatePermutations() {
      return this.generatePermutations(new LinkedList<>(this.getters.values()), new LinkedHashMap<>(), new LinkedList<>());
   }

   private List<Map<String, String>> generatePermutations(LinkedList<ResourceVarTx.Getter> getters, Map<String, String> map, List<Map<String, String>> permutations) {
      if (!getters.isEmpty()) {
         ResourceVarTx.Getter getter = getters.poll();

         for (String s : getter.values) {
            map.put(getter.name, s);
            this.generatePermutations(new LinkedList<>(getters), map, permutations);
         }
      } else {
         permutations.add(ImmutableMap.copyOf(map));
      }

      return permutations;
   }

   public int indexOf(String name) {
      return this.index.getOrDefault(name, -1);
   }

   public static class Adapter extends JsonTypeDeserializer<ResourceVarTx> {
      private final String textureDir;

      public Adapter(String textureDir) {
         this.textureDir = textureDir;
      }

      @Override
      public ResourceVarTx deserialize(JsonReader in) throws IOException {
         String name = "";
         in.beginObject();
         Function<ResourceVarTx, TexturePath> texture = null;
         Map<String, ResourceVarTx.Getter> getters = null;
         boolean dynamic = false;

         while (in.hasNext()) {
            JsonToken next = in.peek();
            if (next == JsonToken.NAME) {
               name = in.nextName();
            } else if (name.equals("texture")) {
               if (next == JsonToken.STRING) {
                  String s = in.nextString();
                  if (!s.isEmpty()) {
                     texture = tx -> new TexturePath(tx, s);
                     continue;
                  }
               } else if (next == JsonToken.BEGIN_OBJECT) {
                  texture = TexturePathModifier.read(in, this.textureDir);
                  continue;
               }

               in.skipValue();
            } else if (name.equals("getters") && next == JsonToken.BEGIN_OBJECT) {
               getters = new LinkedHashMap<>();
               in.beginObject();

               while (in.hasNext()) {
                  if (in.peek() == JsonToken.NAME) {
                     String getterName = in.nextName();
                     if (!getterName.isEmpty() && in.peek() == JsonToken.BEGIN_OBJECT) {
                        ResourceVarTx.Getter getter = readGetter(in, getterName);
                        if (getter != null) {
                           getters.put(getterName, getter);
                        }

                        continue;
                     }
                  }

                  in.skipValue();
               }

               in.endObject();
            } else if (name.equals("isDynamic") && next == JsonToken.BOOLEAN) {
               dynamic = in.nextBoolean();
            } else {
               in.skipValue();
            }
         }

         in.endObject();
         if (texture != null) {
            return new ResourceVarTx(texture, getters != null ? getters : new HashMap<>(), dynamic, this.textureDir);
         } else {
            return null;
         }
      }

      /** Um getter: a chave em JS e os valores possíveis (lista, ou min/max/step). Era um trecho do deserialize. */
      private static ResourceVarTx.Getter readGetter(JsonReader in, String getterName) throws IOException {
         String key = null;
         List<String> values = null;
         in.beginObject();

         while (in.hasNext()) {
            if (in.peek() == JsonToken.NAME) {
               String name = in.nextName();
               JsonToken next = in.peek();
               if (name.equals("key") && next == JsonToken.STRING) {
                  key = in.nextString();
                  continue;
               }

               if (name.equals("values")) {
                  if (next == JsonToken.BEGIN_ARRAY) {
                     values = new LinkedList<>();
                     in.beginArray();

                     while (in.hasNext()) {
                        values.add(in.nextString());
                     }

                     in.endArray();
                     continue;
                  }

                  if (next == JsonToken.BEGIN_OBJECT) {
                     int min = 0;
                     int max = 0;
                     int step = 1;
                     in.beginObject();

                     while (in.hasNext()) {
                        if (in.peek() == JsonToken.NAME) {
                           String s = in.nextName();
                           if (in.peek() == JsonToken.NUMBER) {
                              if (s.equals("min")) {
                                 min = (int)in.nextDouble();
                                 continue;
                              }

                              if (s.equals("max")) {
                                 max = (int)in.nextDouble();
                                 continue;
                              }

                              if (s.equals("step")) {
                                 step = (int)in.nextDouble();
                                 continue;
                              }
                           }
                        }

                        in.skipValue();
                     }

                     values = new LinkedList<>();
                     for (int i = min; i <= max; i += step) {
                        values.add(String.valueOf(i));
                     }

                     in.endObject();
                     continue;
                  }
               }
            }

            in.skipValue();
         }

         in.endObject();
         return key != null && !key.isEmpty() && values != null && !values.isEmpty() ? new ResourceVarTx.Getter(getterName, key, values) : null;
      }
   }

   private static class Getter {
      private final String key;
      private final String name;
      private final ImmutableList<String> values;
      private JSVarInterpreter interpreter;

      public Getter(String name, String key, List<String> values) {
         this.key = key;
         this.name = name;
         this.values = ImmutableList.copyOf(values);
      }

      public Object get(Entity entity, ItemStack stack) {
         if (this.interpreter == null) {
            this.interpreter = JSVarInterpreter.create(this.key, false);
         }

         return this.interpreter.apply(entity);
      }

      @Override
      public String toString() {
         return String.format("{key=\"%s\", values=%s}", this.key, this.values);
      }
   }
}
