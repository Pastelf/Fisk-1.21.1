package com.fiskmods.heroes.client.pack.json.trail;

import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceProvider;

/**
 * Um rastro de speedster (models/trails/*.json): raios atrás do corpo (lightning), raios em volta (flicker),
 * partículas e o vulto (blur), com herança por "parent" e constantes "@NOME".
 * Port: o leitor genérico do original (JsonObjectReader/HPObjectReader, com Gson) virou o {@link #READER} daqui, com
 * o mesmo cache, a mesma herança (init no filho depois de herdar do pai) e o postInit só no arquivo pedido.
 */
public class JsonTrail {
   public static final String MODEL_DIR = "models/trails/";
   public static final Reader READER = new Reader();
   public String parent;
   public Integer fade;
   public Map<String, Object> constants = new HashMap<>();
   public ITrailAspect.V9Wrapper<JsonTrailLightning> lightning;
   public ITrailAspect.V9Wrapper<JsonTrailFlicker> flicker;
   public JsonTrailParticles particles;
   public JsonTrailBlur blur;

   public static JsonTrail read(ResourceProvider manager, String key) throws IOException {
      if (key.startsWith("builtin/lightning_rgb_")) {
         // STUB(port): JsonTrailRGB (raios com a cor girando no tempo); nenhum herói do mod usa. Fica o rastro do Velocity 9.
         return READER.read(manager, ResourceLocation.fromNamespaceAndPath("fiskheroes", "velocity_nine"));
      } else {
         return READER.read(manager, ResourceLocation.parse(key));
      }
   }

   public String getParent() {
      return this.parent;
   }

   public void inherit(JsonTrail parent) throws IOException {
      if (!parent.constants.isEmpty()) {
         if (this.constants.isEmpty()) {
            this.constants = new HashMap<>(parent.constants);
         } else {
            Map<String, Object> map = this.constants;
            this.constants = new HashMap<>(parent.constants);
            this.constants.putAll(map);
         }
      }

      if (parent.lightning != null) {
         if (this.lightning == null) {
            this.lightning = new ITrailAspect.V9Wrapper<>(new JsonTrailLightning());
         }

         this.lightning.get().inherit(parent.lightning.get());
      }

      if (parent.flicker != null) {
         if (this.flicker == null) {
            this.flicker = new ITrailAspect.V9Wrapper<>(new JsonTrailFlicker());
         }

         this.flicker.get().inherit(parent.flicker.get());
      }

      if (parent.particles != null) {
         if (this.particles == null) {
            this.particles = new JsonTrailParticles();
         }

         this.particles.inherit(parent.particles);
      }

      if (parent.blur != null) {
         if (this.blur == null) {
            this.blur = new JsonTrailBlur();
         }

         this.blur.inherit(parent.blur);
      }

      if (this.fade == null && parent.fade != null) {
         this.fade = parent.fade;
      }
   }

   public void init() throws IOException {
      if (this.lightning == null && this.flicker == null && this.particles == null && this.blur == null) {
         throw new IOException("Trail can't have no aspects!");
      } else if (this.fade == null) {
         this.fade = 10;
      }
   }

   public void postInit() throws IOException {
      if (this.lightning != null) {
         this.lightning.get().postInit(this);
      }

      if (this.flicker != null) {
         this.flicker.get().postInit(this);
      }

      if (this.particles != null) {
         this.particles.postInit(this);
      }
   }

   public ITrailAspect getTrailLightning() {
      if (this.lightning != null) {
         return this.lightning;
      } else {
         return this.flicker != null ? this.flicker : ITrailAspect.DEFAULT;
      }
   }

   public static JsonTrail deserialize(JsonReader in) throws IOException {
      JsonTrail trail = new JsonTrail();
      in.beginObject();
      String name = "";

      while (in.hasNext()) {
         JsonToken next = in.peek();
         if (next == JsonToken.NAME) {
            name = in.nextName();
         } else if (name.equals("parent") && next == JsonToken.STRING) {
            trail.parent = in.nextString();
         } else if (name.equals("constants") && next == JsonToken.BEGIN_OBJECT) {
            trail.constants.clear();
            in.beginObject();

            while (in.hasNext()) {
               if (in.peek() == JsonToken.NAME) {
                  String key = in.nextName();
                  Object constant = null;
                  switch (in.peek()) {
                     case BOOLEAN:
                        constant = in.nextBoolean();
                        break;
                     case NUMBER:
                        constant = in.nextDouble();
                        break;
                     case STRING:
                        constant = in.nextString();
                        break;
                     default:
                        in.skipValue();
                  }

                  if (constant != null) {
                     trail.constants.put(key, constant);
                  }
               } else {
                  in.skipValue();
               }
            }

            in.endObject();
         } else if (name.equals("lightning") && next == JsonToken.BEGIN_OBJECT) {
            trail.lightning = new ITrailAspect.V9Wrapper<>((JsonTrailLightning)new JsonTrailLightning().read(in));
         } else if (name.equals("flicker") && next == JsonToken.BEGIN_OBJECT) {
            trail.flicker = new ITrailAspect.V9Wrapper<>((JsonTrailFlicker)new JsonTrailFlicker().read(in));
         } else if (name.equals("particles") && next == JsonToken.BEGIN_OBJECT) {
            trail.particles = (JsonTrailParticles)new JsonTrailParticles().read(in);
         } else if (name.equals("blur") && next == JsonToken.BEGIN_OBJECT) {
            trail.blur = (JsonTrailBlur)new JsonTrailBlur().read(in);
         } else if (name.equals("fade") && next == JsonToken.NUMBER) {
            trail.fade = in.nextInt();
         } else {
            in.skipValue();
         }
      }

      in.endObject();
      return trail;
   }

   public static class Reader {
      private final Map<ResourceLocation, JsonTrail> cache = new HashMap<>();
      private final LinkedList<ResourceLocation> hierarchy = new LinkedList<>();

      public void clearCache() {
         this.cache.clear();
      }

      public JsonTrail read(ResourceProvider manager, ResourceLocation location) throws IOException {
         this.hierarchy.clear();
         JsonTrail trail = this.readInternal(manager, location);
         trail.postInit();
         return trail;
      }

      /** Lê um rastro escrito no código (o reserva do Velocity 9); não entra no cache. */
      public JsonTrail read(ResourceProvider manager, String json, ResourceLocation location) throws IOException {
         this.hierarchy.clear();
         JsonTrail trail = this.construct(manager, new StringReader(json), location);
         trail.postInit();
         return trail;
      }

      private JsonTrail readInternal(ResourceProvider manager, ResourceLocation location) throws IOException {
         JsonTrail cached = this.cache.get(location);
         if (cached != null) {
            return cached;
         }

         ResourceLocation path = location.withPath(MODEL_DIR + location.getPath() + ".json");
         try (java.io.Reader reader = new InputStreamReader(manager.open(path), StandardCharsets.UTF_8)) {
            JsonTrail trail = this.construct(manager, reader, location);
            this.cache.put(location, trail);
            return trail;
         }
      }

      private JsonTrail construct(ResourceProvider manager, java.io.Reader reader, ResourceLocation location) throws IOException {
         JsonTrail trail;
         try {
            JsonReader in = new JsonReader(reader);
            in.setLenient(true); // o Gson do original era leniente (o rastro reserva tem 0xFF4D00 sem aspas)
            trail = deserialize(in);
            this.hierarchy.add(location);
         } catch (Exception e) {
            throw new IOException(String.format("Failed to load trail renderer '%s.json'", location), e);
         }

         if (trail.getParent() != null) {
            ResourceLocation parentLocation = ResourceLocation.parse(trail.getParent());
            if (this.hierarchy.contains(parentLocation)) {
               throw new IOException(String.format("Infinite trail renderer inheritance loop! %s", this.hierarchy));
            }

            trail.inherit(this.readInternal(manager, parentLocation));
         }

         trail.init();
         return trail;
      }
   }
}
