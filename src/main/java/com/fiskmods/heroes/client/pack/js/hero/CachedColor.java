package com.fiskmods.heroes.client.pack.js.hero;

import com.fiskmods.heroes.mapper.Accessor;
import java.awt.Color;
import java.util.Locale;
import net.minecraft.world.phys.Vec3;

@Accessor.HasDefaultValue
@Accessor("JS Renderer Resources")
public class CachedColor {
   private float[] rgb = new float[]{1.0F, 1.0F, 1.0F};
   private int hex = 0xFFFFFF;
   private boolean isNull;

   public CachedColor(boolean empty) {
      this.isNull = empty;
   }

   public CachedColor() {
      this(false);
   }

   public CachedColor(CachedColor color) {
      this.rgb = new float[]{color.rgb[0], color.rgb[1], color.rgb[2]};
      this.hex = color.hex;
      this.isNull = color.isNull;
   }

   @Accessor.ParamNames({"hex"})
   @Accessor.ParamDescs({"Hex color code"})
   @Accessor.Desc("Sets this color to the color represented by the specified hexadecimal value.")
   public CachedColor set(int hex) {
      if (this.hex != hex) {
         this.hex = hex;
         this.rgb = new float[]{(hex >> 16 & 0xFF) / 255.0F, (hex >> 8 & 0xFF) / 255.0F, (hex & 0xFF) / 255.0F};
      }

      this.isNull = false;
      return this;
   }

   @Accessor.ParamNames({"red", "green", "blue"})
   @Accessor.ParamDescs({"The 'red' color component", "The 'green' color component", "The 'blue' color component"})
   @Accessor.Desc("Sets this color to the color represented by the specified red, green, and blue values. These values may range from 0.0 to 1.0 to represent - as fractions - 0 to 255 in regular color space.")
   public CachedColor setRGB(float r, float g, float b) {
      if (this.rgb[0] != r || this.rgb[1] != g || this.rgb[2] != b) {
         this.rgb[0] = r;
         this.rgb[1] = g;
         this.rgb[2] = b;
         this.hex = (int)(r * 255.0F) << 16 | (int)(g * 255.0F) << 8 | (int)(b * 255.0F);
      }

      this.isNull = false;
      return this;
   }

   @Accessor.ParamNames({"hue", "saturation", "brightness"})
   @Accessor.ParamDescs({"The hue color component", "The saturation color component", "The brightness color component"})
   @Accessor.Desc("Sets this color to the color represented by the specified hue, saturation, and brightness values. These values may range from 0.0 to 1.0.")
   public CachedColor setHSB(float h, float s, float b) {
      return this.set(Color.HSBtoRGB(h, s, b));
   }

   @Accessor.Hide
   public int getHex() {
      return this.hex;
   }

   @Accessor.Hide
   public float[] getRGB() {
      return this.rgb;
   }

   @Accessor.Hide
   public Vec3 toVector() {
      return new Vec3(this.rgb[0], this.rgb[1], this.rgb[2]);
   }

   @Accessor.Desc("Checks if this color has been set, or if a \"default\" one should be used instead.")
   public boolean isNull() {
      return this.isNull;
   }

   @Override
   public String toString() {
      return this.isNull ? "null" : "0x" + Integer.toHexString(this.hex).toUpperCase(Locale.ROOT);
   }
}
