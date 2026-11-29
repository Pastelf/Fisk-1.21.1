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
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Function;

public class Climbing implements IPowerProperty<Climbing> {
   public static final Climbing NULL = new Climbing(0.0F, 0.0F, 0.0F, -1, (int[][])null) {
      @Override
      public float getSpeed() {
         return 0.0F;
      }

      @Override
      public float getRange() {
         return 0.0F;
      }

      @Override
      public float getTolerance() {
         return 0.0F;
      }
   };
   private final float speed;
   private final float range;
   private final float tolerance;
   public final int minAnchors;
   public final int[][] zones;
   private Rule<Float>[] rules = new Rule[3];

   public Climbing(float speed, float range, float tolerance, int minAnchors, int[][] zones) {
      this.speed = speed;
      this.range = range;
      this.tolerance = tolerance;
      this.minAnchors = minAnchors;
      this.zones = zones;
   }

   public Climbing init(ModifierEntry entry, PathJoiner key, Function<PathJoiner, Rule<Float>> getter) {
      this.rules[0] = getter.apply(key.add("speed"));
      this.rules[1] = getter.apply(key.add("range"));
      this.rules[2] = getter.apply(key.add("tolerance"));
      return this;
   }

   public float getSpeed() {
      return this.speed * this.rules[0].get();
   }

   public float getRange() {
      return this.range * this.rules[1].get();
   }

   public float getTolerance() {
      return this.tolerance * this.rules[2].get();
   }

   public static Climbing read(JsonReader in) throws IOException {
      if (in.peek() != JsonToken.BEGIN_OBJECT) {
         return null;
      } else {
         float speed = 0.1F;
         float range = 3.0F;
         float tolerance = 4.0F;
         int minAnchors = -1;
         int[][] zones = (int[][])null;
         in.beginObject();

         while (in.hasNext()) {
            if (in.peek() == JsonToken.NAME) {
               String name = in.nextName();
               if (name.equals("speed") && in.peek() == JsonToken.NUMBER) {
                  speed = (float)in.nextDouble();
                  continue;
               }

               if (name.equals("range") && in.peek() == JsonToken.NUMBER) {
                  range = (float)in.nextDouble();
                  continue;
               }

               if (name.equals("tolerance") && in.peek() == JsonToken.NUMBER) {
                  tolerance = (float)in.nextDouble();
                  continue;
               }

               if (name.equals("minAnchorPoints") && in.peek() == JsonToken.NUMBER) {
                  minAnchors = (int)in.nextDouble();
                  continue;
               }

               if (name.equals("anchorPointZones") && in.peek() == JsonToken.BEGIN_ARRAY) {
                  List<Set<Climbing.Direction>> list = new ArrayList<>();
                  in.beginArray();

                  while (in.hasNext()) {
                     if (in.peek() == JsonToken.BEGIN_ARRAY) {
                        list.add(JsonHelper.readEnumSet(in, Climbing.Direction::valueOf));
                     } else {
                        in.skipValue();
                     }
                  }

                  if (!list.isEmpty()) {
                     zones = new int[list.size()][3];

                     for (int i = 0; i < list.size(); i++) {
                        int[] array = zones[i];
                        list.get(i).forEach(t -> t.imprint(array));
                     }
                  }

                  in.endArray();
                  continue;
               }
            }

            in.skipValue();
         }

         in.endObject();
         return new Climbing(speed, range, tolerance, minAnchors, zones);
      }
   }

   private static enum Direction {
      RIGHT(1, 0, 0),
      LEFT(-1, 0, 0),
      TOP(0, 1, 0),
      BOTTOM(0, -1, 0),
      FRONT(0, 0, 1),
      BACK(0, 0, -1);

      private final int x;
      private final int y;
      private final int z;

      private Direction(int x, int y, int z) {
         this.x = x;
         this.y = y;
         this.z = z;
      }

      void imprint(int[] array) {
         if (this.x != 0) {
            array[0] = this.x;
         }

         if (this.y != 0) {
            array[1] = this.y;
         }

         if (this.z != 0) {
            array[2] = this.z;
         }
      }
   }

   public static class Property extends PowerPropertyObj<Climbing> {
      public Property(String name) {
         super(name, JsonType.CLIMBING);
      }

      @Override
      public void onRegister(Modifier modifier, PathJoiner key) {
         this.registerRule(key.add("speed"), true);
         this.registerRule(key.add("range"), true);
         this.registerRule(key.add("tolerance"), false);
      }
   }
}
