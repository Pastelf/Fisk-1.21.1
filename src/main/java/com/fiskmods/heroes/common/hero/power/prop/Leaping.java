package com.fiskmods.heroes.common.hero.power.prop;

import com.fiskmods.heroes.client.pack.json.JsonHelper;
import com.fiskmods.heroes.client.pack.json.JsonType;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PathJoiner;
import com.fiskmods.heroes.common.hero.power.PowerPropertyObj;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.function.Function;

public class Leaping implements IPowerProperty<Leaping> {
   public static final Leaping DEFAULT = new Leaping(1.5F, 0.2F);
   private final float forward;
   private final float up;
   private Rule<Float>[] rules = new Rule[2];

   public Leaping(float... data) {
      this.forward = data[0];
      this.up = data[1];
   }

   public Leaping init(ModifierEntry entry, PathJoiner key, Function<PathJoiner, Rule<Float>> getter) {
      this.rules[0] = getter.apply(key.add("horiz"));
      this.rules[1] = getter.apply(key.add("vert"));
      return this;
   }

   public float getForward() {
      return this.forward * this.rules[0].get();
   }

   public float getUp() {
      return this.up * this.rules[1].get();
   }

   public static Leaping read(JsonReader in) throws IOException {
      return in.peek() == JsonToken.BEGIN_ARRAY ? new Leaping(JsonHelper.readArray(in, new float[2], t -> t)) : null;
   }

   public static class Property extends PowerPropertyObj<Leaping> {
      public Property(String name) {
         super(name, JsonType.LEAPING);
      }

      @Override
      public void onRegister(Modifier modifier, PathJoiner key) {
         this.registerRule(key.add("horiz"), true);
         this.registerRule(key.add("vert"), true);
      }
   }
}
