package com.fiskmods.heroes.client.texture;

import com.mojang.blaze3d.platform.NativeImage;
import java.awt.Color;
import java.io.IOException;
import java.io.InputStream;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceProvider;

/**
 * As contas de imagem das texturas compostas.
 * Port: o BufferedImage (com o DataBufferInt em ARGB) virou o {@link Image}, um int[] ARGB; a leitura e o envio para a
 * placa usam o NativeImage da 1.21 (que guarda ABGR). O resto do TextureHelper do original (preto e branco, o atlas dos
 * heróis, as texturas do Nexus) entra quando algo precisar.
 */
public class TextureHelper {
   public static final ResourceLocation MISSING_TEXTURE = MissingTextureAtlasSprite.getLocation();

   /** Uma imagem em ARGB, linha por linha (era o BufferedImage do tipo 2, TYPE_INT_ARGB). */
   public record Image(int width, int height, int[] data) {
      public Image(int width, int height) {
         this(width, height, new int[width * height]);
      }

      public int get(int x, int y) {
         return this.data[x + y * this.width];
      }
   }

   /** Copia a imagem esticada para o tamanho dado, sem filtro (vizinho mais próximo, como o original). */
   public static Image createCopy(Image image, int width, int height) {
      Image copy = new Image(width, height);
      for (int y = 0; y < height; y++) {
         int sy = y * image.height / height;
         for (int x = 0; x < width; x++) {
            copy.data[x + y * width] = image.data[x * image.width / width + sy * image.width];
         }
      }

      return copy;
   }

   public static Image readImage(ResourceProvider manager, ResourceLocation location) throws IOException {
      try (InputStream stream = manager.open(location); NativeImage image = NativeImage.read(stream)) {
         return fromNative(image);
      }
   }

   public static Image fromNative(NativeImage image) {
      Image out = new Image(image.getWidth(), image.getHeight());
      for (int y = 0; y < out.height; y++) {
         for (int x = 0; x < out.width; x++) {
            out.data[x + y * out.width] = abgrToArgb(image.getPixelRGBA(x, y));
         }
      }

      return out;
   }

   public static NativeImage toNative(Image image) {
      NativeImage out = new NativeImage(image.width, image.height, false);
      for (int y = 0; y < image.height; y++) {
         for (int x = 0; x < image.width; x++) {
            out.setPixelRGBA(x, y, abgrToArgb(image.get(x, y)));
         }
      }

      return out;
   }

   /** Troca o vermelho com o azul (serve nos dois sentidos, ABGR ↔ ARGB). */
   static int abgrToArgb(int c) {
      return c & 0xFF00FF00 | (c & 0xFF) << 16 | c >> 16 & 0xFF;
   }

   public static Image modifyTexture(Image src, Image other, TextureOperation operation) {
      int width = Math.max(src.width, other.width);
      int height = Math.max(src.height, other.height);
      src = createCopy(src, width, height);
      other = createCopy(other, width, height);
      for (int i = 0; i < src.data.length; i++) {
         src.data[i] = operation.apply(src.data[i], other.data[i]);
      }

      return src;
   }

   public static Image hueShiftTexture(Image src, float degrees) {
      float hueShift = degrees / 360.0F;
      src = createCopy(src, src.width, src.height);
      for (int i = 0; i < src.data.length; i++) {
         int c = src.data[i];
         float[] hsb = Color.RGBtoHSB(c >> 16 & 0xFF, c >> 8 & 0xFF, c & 0xFF, null);
         src.data[i] = c & 0xFF000000 | Color.HSBtoRGB((hsb[0] + hueShift) % 1.0F, hsb[1], hsb[2]) & 0xFFFFFF;
      }

      return src;
   }
}
