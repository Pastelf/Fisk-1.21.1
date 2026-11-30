package com.fiskmods.heroes.util;

import com.fiskmods.heroes.FiskHeroes;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * STUB(port): a interpolação pelo partial tick e as cores (o faceVec virou SHRenderHooks.faceVec, só do cliente). O resto do SHRenderHelper (desenho de
 * itens, GUI, luz...) entra com os sistemas que o usam.
 */
public class SHRenderHelper {
   public static final Vec3 WHITE = new Vec3(1.0, 1.0, 1.0);
   public static final Vec3 RED = new Vec3(1.0, 0.0, 0.0);

   public static double interpolate(double curr, double prev) {
      return FiskMath.lerp(prev, curr, (double)FiskHeroes.proxy.getRenderTick());
   }

   public static float interpolate(float curr, float prev) {
      return FiskMath.lerp(prev, curr, FiskHeroes.proxy.getRenderTick());
   }

   public static Vec3 getColorFromHex(int hex) {
      float r = (float)(hex >> 16 & 0xFF) / 255.0F;
      float g = (float)(hex >> 8 & 0xFF) / 255.0F;
      float b = (float)(hex & 0xFF) / 255.0F;
      return new Vec3(r, g, b);
   }

   public static int getHex(Vec3 color) {
      int r = (int)Math.round(color.x * 255.0);
      int g = (int)Math.round(color.y * 255.0);
      int b = (int)Math.round(color.z * 255.0);
      return r << 16 | g << 8 | b;
   }

   public static Vec3 fade(Vec3 from, Vec3 to, float percentage) {
      percentage = Mth.clamp(percentage, 0.0F, 1.0F);
      if (percentage == 1.0F) {
         return to;
      } else {
         return percentage == 0.0F ? from : from.scale(1.0F - percentage).add(to.scale(percentage));
      }
   }

   public static Vec3 fade(int from, int to, float percentage) {
      if (percentage == 1.0F) {
         return getColorFromHex(to);
      } else {
         return percentage == 0.0F ? getColorFromHex(from) : fade(getColorFromHex(from), getColorFromHex(to), percentage);
      }
   }
}
