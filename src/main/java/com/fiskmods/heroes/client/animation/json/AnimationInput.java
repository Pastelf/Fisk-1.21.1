package com.fiskmods.heroes.client.animation.json;

import com.fiskmods.heroes.client.animation.fsk.AnimationType;
import com.fiskmods.heroes.client.animation.fsk.FskAnimation;
import com.fiskmods.heroes.client.animation.fsk.IAnimation;
import com.fiskmods.heroes.client.pack.json.JsonHelper;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceProvider;

public class AnimationInput {
   public static final String DEFAULT_KEY = "DEFAULT";
   public final String key;
   private final String[] files;
   private IAnimation<?> compiled;

   public AnimationInput(String key, String[] files) {
      this.key = key;
      this.files = files;
   }

   public IAnimation<?> get() {
      return this.compiled;
   }

   @SuppressWarnings("unchecked")
   public <T> IAnimation<T> load(ResourceProvider manager, AnimationType<T> type) throws IOException {
      if (this.compiled == null) {
         this.compiled = this.files.length > 0 ? this.loadInternal(manager, type) : IAnimation.empty();
      }

      return (IAnimation<T>)this.compiled;
   }

   private <T> IAnimation<T> loadInternal(ResourceProvider manager, AnimationType<T> type) throws IOException {
      if (this.files.length == 1) {
         return FskAnimation.read(manager, ResourceLocation.parse(this.files[0]), type);
      } else {
         StringBuilder script = new StringBuilder();

         for (String file : this.files) {
            FskAnimation<T> fsk = FskAnimation.readInternal(manager, ResourceLocation.parse(file), type);
            script.append(fsk.rawScript).append("\n");
         }

         return FskAnimation.read(script.toString(), type);
      }
   }

   public static AnimationInput read(JsonReader in, String key) throws IOException {
      if (in.peek() == JsonToken.STRING) {
         return new AnimationInput(key, new String[]{in.nextString()});
      } else if (in.peek() == JsonToken.BEGIN_ARRAY) {
         List<String> list = new ArrayList<>();
         JsonHelper.iterateStrings(in, s -> {
            if (s.endsWith(".anim.json")) {
               throw new IllegalArgumentException("Cannot reference another anim.json file as an input: " + s);
            } else {
               list.add(s);
            }
         });
         return new AnimationInput(key, list.toArray(new String[0]));
      } else {
         return null;
      }
   }
}
