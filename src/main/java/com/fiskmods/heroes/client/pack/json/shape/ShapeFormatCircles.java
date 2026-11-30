package com.fiskmods.heroes.client.pack.json.shape;

import com.fiskmods.heroes.client.pack.json.JsonHelper;
import com.fiskmods.heroes.util.function.QuadConsumer;
import com.google.gson.stream.JsonReader;
import java.io.IOException;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector2f;

/** Círculos (polígonos regulares): cada forma é [lados, raio], com rotação e giro no tempo. */
public enum ShapeFormatCircles implements IShapeFormat {
   INSTANCE;

   @Override
   public float[] read(JsonReader in) throws IOException {
      return JsonHelper.readArray(in, new float[2], f -> f);
   }

   @Override
   public void renderLines(JsonShape shape, Entity entity, float scale, float mult, float ticks, QuadConsumer<Vec3, Vec3, Vector2f, Long> func) {
      int i = 0;

      for (ShapeEntry entry : shape.shapes) {
         float sides = entry.data[0];
         float radius = entry.data[1];
         float spin = entry.spin == null ? Mth.sin((float)(1 + i)) : entry.spin;
         float a = (float)Math.toRadians((double)(shape.maxAngle / sides)) * mult;
         // Port: o Vec3 da 1.21 é imutável; cada rotateAround* virou um xRot/yRot que devolve o vetor novo.
         Vec3 vec3 = new Vec3(0.0, (double)(Mth.sin((ticks + (float)i) / 5.0F) / 30.0F * scale), (double)(radius * scale))
            .xRot(entry.rotation[0])
            .yRot(entry.rotation[1] * mult + Mth.sin((float)(1 + i)) * 3.14F * (1.0F - mult) - spin * ticks / 20.0F)
            .xRot(entry.rotation[2]);
         Vec3 prev = null;

         for (int j = 0; (float)j <= sides; j++) {
            Vec3 curr = vec3;
            if (j > 0) {
               func.accept(prev, curr, entry.size, entry.seed + (long)(j * 35160));
            }

            prev = curr;
            vec3 = vec3.yRot(a);
         }

         i++;
      }
   }
}
