package com.fiskmods.heroes.common.hero.power.prop;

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

public class Gliding implements IPowerProperty<Gliding> {
   public static final Gliding DEFAULT = new Gliding(1.0F, 1.0F, 1.0F, 0.0F);
   private final float speed;
   private final float lift;
   private final float gravity;
   private final float stall;
   private Rule<Float>[] rules = new Rule[4];

   public Gliding(float speed, float lift, float gravity, float stall) {
      this.speed = speed;
      this.lift = lift;
      this.gravity = gravity;
      this.stall = stall;
   }

   public Gliding init(ModifierEntry entry, PathJoiner key, Function<PathJoiner, Rule<Float>> getter) {
      this.rules[0] = getter.apply(key.add("speed"));
      this.rules[1] = getter.apply(key.add("lift"));
      this.rules[2] = getter.apply(key.add("gravity"));
      this.rules[3] = getter.apply(key.add("stall"));
      return this;
   }

   public float getSpeed() {
      return this.speed * this.rules[0].get();
   }

   public float getLift() {
      return this.lift * this.rules[1].get();
   }

   public float getGravity() {
      return this.gravity * this.rules[2].get();
   }

   public float getStall() {
      return this.stall * this.rules[3].get();
   }

   public static Gliding read(JsonReader in) throws IOException {
      if (in.peek() != JsonToken.BEGIN_OBJECT) {
         return null;
      } else {
         float speed = 1.0F;
         float lift = 1.0F;
         float gravity = 1.0F;
         float stall = 0.0F;
         in.beginObject();

         while (in.hasNext()) {
            if (in.peek() == JsonToken.NAME) {
               String name = in.nextName();
               if (in.peek() == JsonToken.NUMBER) {
                  switch (name) {
                     case "speed":
                        speed = (float)in.nextDouble();
                        continue;
                     case "lift":
                        lift = (float)in.nextDouble();
                        continue;
                     case "gravity":
                        gravity = (float)in.nextDouble();
                        continue;
                     case "stall":
                        stall = (float)in.nextDouble();
                        continue;
                  }
               }
            }

            in.skipValue();
         }

         in.endObject();
         return new Gliding(speed, lift, gravity, stall);
      }
   }

   public static class Property extends PowerPropertyObj<Gliding> {
      public Property(String name) {
         super(name, JsonType.GLIDING);
      }

      @Override
      public void onRegister(Modifier modifier, PathJoiner key) {
         this.registerRule(key.add("speed"), false);
         this.registerRule(key.add("lift"), false);
         this.registerRule(key.add("gravity"), false);
         this.registerRule(key.add("stall"), false);
      }
   }
}
