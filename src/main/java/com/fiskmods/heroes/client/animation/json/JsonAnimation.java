package com.fiskmods.heroes.client.animation.json;

import com.fiskmods.heroes.client.animation.fsk.AnimationType;
import com.fiskmods.heroes.client.animation.fsk.FskAnimation;
import com.fiskmods.heroes.client.animation.fsk.IAnimation;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceProvider;

/**
 * Uma animação .anim.json: várias entradas .fsk (inputs) e a sequência que reparte o {data} entre elas.
 * Port: o original lia pelo JsonObjectReader (com Gson e o IJsonObject de herança, que aqui não faz nada); como ele
 * desligava o cache, aqui o arquivo é lido direto do ResourceProvider pelo mesmo Adapter.
 */
public class JsonAnimation<T> implements IAnimation<T> {
   private final Map<String, AnimationInput> inputs = new HashMap<>();
   private final AnimationSequence sequence = new AnimationSequence();
   private final List<IAnimation<T>> currAnimations = new ArrayList<>();

   public static <T> JsonAnimation<T> read(ResourceProvider manager, ResourceLocation location) throws IOException {
      ResourceLocation path = location.withPath(FskAnimation.MODEL_DIR + location.getPath() + ".json");
      try (Reader reader = new InputStreamReader(manager.open(path), StandardCharsets.UTF_8)) {
         return Adapter.deserialize(new JsonReader(reader));
      } catch (Exception e) {
         throw new IOException(String.format("Failed to load anim.json animation '%s'", location), e);
      }
   }

   public void load(ResourceProvider manager, AnimationType<T> type) throws IOException {
      for (AnimationInput input : this.inputs.values()) {
         input.load(manager, type);
      }
   }

   @SuppressWarnings("unchecked")
   private IAnimation<T> get(AnimationInput input) {
      return (IAnimation<T>)input.get();
   }

   public IAnimation<T> get() {
      return this.inputs.size() == 1 ? this.get(this.inputs.values().iterator().next()) : this;
   }

   @Override
   public void init(String[] varNames) {
      this.inputs.values().forEach(t -> this.get(t).init(varNames));
   }

   @Override
   public void addListener(BiConsumer<String, double[]> listener) {
      this.inputs.values().forEach(t -> this.get(t).addListener(listener));
   }

   @Override
   public void setup(T setup) {
      this.inputs.values().forEach(t -> this.get(t).setup(setup));
   }

   @Override
   public void set(int index, double value) {
      this.currAnimations.forEach(t -> t.set(index, value));
   }

   @Override
   public IAnimation<T> prime(float... data) {
      this.currAnimations.clear();

      for (AnimationInput input : this.inputs.values()) {
         float[] array = Arrays.copyOf(data, data.length);
         if (this.sequence.apply(input, array)) {
            this.get(input).prime(array);
            this.currAnimations.add(this.get(input));
         }
      }

      return this;
   }

   @Override
   public IAnimation<T> acceptData() {
      this.currAnimations.forEach(IAnimation::acceptData);
      return this;
   }

   @Override
   public void apply(T model) {
      this.currAnimations.forEach(t -> t.apply(model));
   }

   @Override
   public void run() {
      this.currAnimations.forEach(IAnimation::run);
   }

   public static class Adapter {
      public static <T> JsonAnimation<T> deserialize(JsonReader in) throws IOException {
         JsonAnimation<T> anim = new JsonAnimation<>();
         in.beginObject();

         while (in.hasNext()) {
            if (in.peek() == JsonToken.NAME) {
               String name = in.nextName();
               if (name.equals("inputs")) {
                  if (in.peek() == JsonToken.BEGIN_OBJECT) {
                     in.beginObject();

                     while (in.hasNext()) {
                        if (in.peek() == JsonToken.NAME) {
                           AnimationInput input = AnimationInput.read(in, name = in.nextName());
                           if (input != null) {
                              anim.inputs.put(name, input);
                              continue;
                           }
                        }

                        in.skipValue();
                     }

                     in.endObject();
                     continue;
                  }

                  AnimationInput input = AnimationInput.read(in, AnimationInput.DEFAULT_KEY);
                  if (input != null) {
                     anim.inputs.put(input.key, input);
                     continue;
                  }
               } else if (name.equals("sequence")) {
                  anim.sequence.read(in);
                  continue;
               }
            }

            in.skipValue();
         }

         in.endObject();
         return anim;
      }
   }
}
