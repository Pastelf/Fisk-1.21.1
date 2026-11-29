package com.fiskmods.heroes.common.hero.power.prop;

import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;

public class Collision {
   public static final Collision GLIDING = new Collision(true, true, true, true);
   public static final Collision FLIGHT = new Collision(false, true, false, true);
   public final boolean blocksStop;
   public final boolean blocksDamage;
   public final boolean entitiesStop;
   public final boolean entitiesDamage;

   public Collision(boolean blocksStop, boolean blocksDamage, boolean entitiesStop, boolean entitiesDamage) {
      this.blocksStop = blocksStop;
      this.blocksDamage = blocksDamage;
      this.entitiesStop = entitiesStop;
      this.entitiesDamage = entitiesDamage;
   }

   public boolean any() {
      return this.blocksStop || this.blocksDamage || this.entitiesStop || this.entitiesDamage;
   }

   public static Collision read(JsonReader in) throws IOException {
      if (in.peek() != JsonToken.BEGIN_OBJECT) {
         return null;
      } else {
         boolean blocksStop = true;
         boolean blocksDamage = true;
         boolean entitiesStop = true;
         boolean entitiesDamage = true;
         in.beginObject();

         while (in.hasNext()) {
            if (in.peek() == JsonToken.NAME) {
               String name = in.nextName();
               if ((name.equals("blocks") || name.equals("entities")) && in.peek() == JsonToken.BEGIN_OBJECT) {
                  boolean blocks = name.equals("blocks");
                  in.beginObject();

                  while (in.hasNext()) {
                     if (in.peek() == JsonToken.NAME) {
                        name = in.nextName();
                        if (in.peek() == JsonToken.BOOLEAN) {
                           if (name.equals("stopFlying")) {
                              if (blocks) {
                                 blocksStop = in.nextBoolean();
                              } else {
                                 entitiesStop = in.nextBoolean();
                              }
                              continue;
                           }

                           if (blocks && name.equals("takeDamage")) {
                              blocksDamage = in.nextBoolean();
                              continue;
                           }

                           if (!blocks && name.equals("dealDamage")) {
                              entitiesDamage = in.nextBoolean();
                              continue;
                           }
                        }
                     }

                     in.skipValue();
                  }

                  in.endObject();
                  continue;
               }
            }

            in.skipValue();
         }

         in.endObject();
         return new Collision(blocksStop, blocksDamage, entitiesStop, entitiesDamage);
      }
   }
}
