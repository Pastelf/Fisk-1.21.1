package com.fiskmods.heroes.common.shield;

import com.fiskmods.heroes.common.data.var.Vars;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import net.minecraft.world.entity.LivingEntity;

public class Shield {
   public static final Shield DEFAULT = new Shield(80.0F, 10.0F, 20, 100);
   public final float health;
   public final float regeneration;
   public final int recoveryDelay;
   public final int cooldown;

   public Shield(float health, float regeneration, int recoveryDelay, int cooldown) {
      this.health = health;
      this.regeneration = regeneration;
      this.recoveryDelay = recoveryDelay;
      this.cooldown = cooldown;
   }

   public boolean hit(LivingEntity entity, float damage) {
      float f = Vars.SHIELD_DAMAGE.get(entity) + damage;
      Vars.TICKS_SINCE_SHIELD_DAMAGED.set(entity, (short)0).sync();
      if (Vars.SHIELD_DAMAGE.set(entity, f).sync().success() && f >= this.health) {
         Vars.SHIELD_COOLDOWN.set(entity, (short)this.cooldown).sync();
         return true;
      } else {
         return false;
      }
   }

   public static Shield read(JsonReader in) throws IOException {
      if (in.peek() != JsonToken.BEGIN_OBJECT) {
         return null;
      } else {
         float health = 100.0F;
         float regeneration = 10.0F;
         int recoveryDelay = 20;
         int cooldown = 100;
         in.beginObject();

         while (in.hasNext()) {
            if (in.peek() == JsonToken.NAME) {
               String name = in.nextName();
               if (in.peek() == JsonToken.NUMBER) {
                  switch (name) {
                     case "health":
                        health = (float)in.nextDouble();
                        continue;
                     case "regeneration":
                        regeneration = (float)in.nextDouble();
                        continue;
                     case "recoveryDelay":
                        recoveryDelay = (int)in.nextDouble();
                        continue;
                     case "cooldown":
                        cooldown = (int)in.nextDouble();
                        continue;
                  }
               }
            }

            in.skipValue();
         }

         in.endObject();
         return new Shield(health, regeneration, recoveryDelay, cooldown);
      }
   }
}
