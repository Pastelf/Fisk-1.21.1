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

/** Caixas em arame: cada forma são os 8 cantos (24 números), ligados pelas arestas e diagonais do vertexMatrix. */
public enum ShapeFormatWireframe implements IShapeFormat {
   INSTANCE;

   private final int[][] vertexMatrix = new int[][]{{0, 1, 3, 2, 0, 4, 6, 2}, {6, 7, 5, 4}, {3, 7}, {1, 5, 0}, {3, 6, 0, 3, 5, 6}};

   @Override
   public float[] read(JsonReader in) throws IOException {
      return JsonHelper.readArray(in, new float[24], f -> f);
   }

   @Override
   public void renderLines(JsonShape shape, Entity entity, float scale, float mult, float ticks, QuadConsumer<Vec3, Vec3, Vector2f, Long> func) {
      float f1 = mult / 2.0F;
      int i = 0;

      for (ShapeEntry entry : shape.shapes) {
         float f = (float)((double)(entry.data.length * 360) / Math.PI);

         for (int[] aint : this.vertexMatrix) {
            Vec3 prev = null;

            for (int j = 0; j < aint.length; j++) {
               int k = aint[j] * 3;
               Vec3 curr = new Vec3(
                  (double)(FiskMath.lerp(Mth.sin((float)i * f) * f1, entry.data[k], mult) * scale),
                  (double)(FiskMath.lerp(Mth.cos((float)i * f) * f1, entry.data[k + 1], mult) * scale),
                  (double)(entry.data[k + 2] * mult * scale)
               );
               if (j > 0) {
                  func.accept(prev, curr, entry.size, entry.seed);
               }

               prev = curr;
               i++;
            }
         }
      }
   }
}
