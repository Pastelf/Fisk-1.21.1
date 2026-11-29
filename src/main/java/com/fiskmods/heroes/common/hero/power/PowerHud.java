package com.fiskmods.heroes.common.hero.power;

import com.fiskmods.heroes.client.pack.json.BoolData;
import com.fiskmods.heroes.client.pack.json.FloatData;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.pack.HeroPackLoader;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import net.neoforged.fml.loading.FMLEnvironment;
import java.io.IOException;
import java.util.function.BiFunction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

public class PowerHud {
   private final PowerHud.Type type;
   public final FloatData data;
   public final ResourceLocation texture;
   public final BiFunction<HeroIteration, Entity, Vec3> color;
   public BoolData condition = BoolData.NULL;
   public float fade;
   public float prevFade;
   public float variable;
   public float prevVariable;
   public float target;

   private PowerHud(PowerHud.Type type, FloatData data, BoolData condition, ResourceLocation texture, BiFunction<HeroIteration, Entity, Vec3> color) {
      this.type = type;
      this.data = data;
      this.condition = condition;
      this.texture = texture;
      this.color = color;
   }

   public PowerHud.Type getType() {
      return this.type;
   }

   public Vec3 getColor(Player player, HeroIteration iter, Vec3 defColor) {
      return this.color != null ? this.color.apply(iter, player) : defColor;
   }

   public float getData(Player player) {
      return this.data.get(player, 0.0F);
   }

   public boolean shouldRender(Player player) {
      return this.condition.get(player, true);
   }

   public void onUpdate(Player player) {
      HeroPackLoader.loaded().ifPresent(() -> {
         if (this.type.hasFade()) {
            this.prevFade = this.fade;
            this.prevVariable = this.variable;
            if (this.shouldRender(player)) {
               if (this.fade < 1.0F) {
                  this.fade = Math.min(this.fade + 0.2F, 1.0F);
               }
            } else if (this.fade > 0.0F) {
               this.fade = Math.max(this.fade - 0.2F, 0.0F);
            }
         } else {
            this.fade = 0.0F;
         }

         if (this.type == PowerHud.Type.DIAL) {
            this.variable = this.variable + (this.target - this.variable) / 3.0F;
            if ((double)Math.abs(this.variable) < 0.001) {
               this.variable = 0.0F;
            }
         } else {
            this.variable = 0.0F;
         }
      }, () -> {
         this.fade = 0.0F;
         this.variable = 0.0F;
      });
   }

   public static PowerHud read(JsonReader in) throws IOException {
      PowerHud.Type type = null;
      FloatData data = null;
      BoolData condition = BoolData.NULL;
      ResourceLocation texture = null;
      BiFunction<HeroIteration, Entity, Vec3> color = null;
      in.beginObject();

      while (in.hasNext()) {
         if (in.peek() == JsonToken.NAME) {
            String name = in.nextName();
            if (name.equals("type") && in.peek() == JsonToken.STRING) {
               type = PowerHud.Type.valueOf(in.nextString());
               continue;
            }

            if (FMLEnvironment.dist.isClient()) {
               if (name.equals("data")) {
                  data = FloatData.read(in);
                  if (data == FloatData.NULL) {
                     data = null;
                  }
                  continue;
               }

               if (name.equals("condition")) {
                  condition = BoolData.read(in);
                  continue;
               }

               if (name.equals("texture") && in.peek() == JsonToken.STRING) {
                  texture = ResourceLocation.parse(in.nextString()); // STUB(port): SHResourceHandler.loadAndListen(texture) (recarga da textura do HUD)
                  continue;
               }

               if (name.equals("color")) {
                  color = readColor(in);
                  continue;
               }
            }
         }

         in.skipValue();
      }

      in.endObject();
      return type != null && data != null ? new PowerHud(type, data, condition, texture, color) : null;
   }

   private static BiFunction<HeroIteration, Entity, Vec3> readColor(JsonReader in) throws IOException {
      if (in.peek() == JsonToken.NUMBER) {
         Vec3 v = colorFromHex((int)in.nextDouble());
         return (iter, entity) -> v;
      } else if (in.peek() == JsonToken.STRING) {
         String s = in.nextString();
         if (s.matches("^\\w+?:\\w+$")) {
            // STUB(port): cor tirada de uma propriedade de render do herói (HeroRenderProp/AbstractRenderPropColor, Fase 5)
            return (iter, entity) -> RED;
         } else {
            try {
               Vec3 v = colorFromHex(Integer.decode(s));
               return (iter, entity) -> v;
            } catch (NumberFormatException var3) {
               throw new IOException(var3);
            }
         }
      } else {
         in.skipValue();
         return null;
      }
   }

   private static final Vec3 RED = new Vec3(1.0, 0.0, 0.0);

   /** Port: era SHRenderHelper.getColorFromHex. */
   private static Vec3 colorFromHex(int hex) {
      return new Vec3((hex >> 16 & 0xFF) / 255.0, (hex >> 8 & 0xFF) / 255.0, (hex & 0xFF) / 255.0);
   }

   public static enum Type {
      CHARGE,
      PROGRESS,
      CIRCLE,
      DIAL;

      public boolean hasFade() {
         return this == DIAL;
      }

      public static PowerHud.Type get(String key) {
         try {
            return valueOf(key);
         } catch (IllegalArgumentException var2) {
            return null;
         }
      }
   }
}
