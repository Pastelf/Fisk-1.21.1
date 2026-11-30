package com.fiskmods.heroes.client.pack.json.shape;

import com.fiskmods.heroes.client.pack.json.JsonHelper;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.function.QuadConsumer;
import com.google.gson.stream.JsonReader;
import java.io.IOException;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector2f;

/** Linhas soltas: cada forma é uma lista de pontos x, y, z ligados em sequência. */
public enum ShapeFormatLines implements IShapeFormat {
   INSTANCE;

   @Override
   public float[] read(JsonReader in) throws IOException {
      return JsonHelper.readArray(in, f -> f);
   }

   @Override
   public void renderLines(JsonShape shape, Entity entity, float scale, float mult, float ticks, QuadConsumer<Vec3, Vec3, Vector2f, Long> func) {
      float f1 = mult / 2.0F;
      int i = 0;

      for (ShapeEntry entry : shape.shapes) {
         float f = (float)((double)(entry.data.length * 360) / Math.PI);
         Vec3 prev = null;

         for (int j = 0; j < entry.data.length - 2; j += 3) {
            Vec3 curr = new Vec3(
               (double)(FiskMath.lerp(Mth.sin((float)i * f) * f1, entry.data[j], mult) * scale),
               (double)(FiskMath.lerp(Mth.cos((float)i * f) * f1, entry.data[j + 1], mult) * scale),
               (double)(entry.data[j + 2] * mult * scale)
            );
            if (j > 0) {
               func.accept(prev, curr, entry.size, entry.seed + (long)(j * 35160));
            }

            prev = curr;
            i++;
         }
      }
   }
}
