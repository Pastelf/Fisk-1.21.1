package com.fiskmods.heroes.client.texture;

import com.fiskmods.heroes.client.pack.json.hero.ResourceVarTx;
import com.fiskmods.heroes.client.pack.json.hero.TexturePath;
import com.fiskmods.heroes.client.pack.json.stitcher.JsonTextureStitcher;
import com.fiskmods.heroes.common.Pair;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.TextureUtil;
import com.mojang.blaze3d.systems.RenderSystem;
import java.io.IOException;
import java.util.List;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceProvider;

/**
 * Uma textura gerada de uma textura composta (.tx.json com "in"/"out"): a textura de entrada com as operações em
 * ordem (XOR, OR, HUE, STITCH...).
 * Port: era um SimpleTexture com o BufferedImage enviado pelo TextureUtil; aqui as contas ficam no compose (testável
 * sem a placa) e o envio usa o NativeImage, na thread de render, como o DynamicTexture da 1.21.
 */
public class StitchedTexture extends AbstractTexture {
   private final ResourceLocation textureLocation;
   private final List<Pair<TextureOperation, Object>> transforms;
   private final ResourceVarTx tx;
   private final Object[] args;

   public StitchedTexture(ResourceLocation texture, ResourceVarTx tx, List<Pair<TextureOperation, Object>> transforms, Object[] args) {
      this.textureLocation = texture;
      this.tx = tx;
      this.args = args;
      this.transforms = transforms;
   }

   @Override
   public void load(ResourceManager manager) throws IOException {
      NativeImage image = TextureHelper.toNative(this.compose(manager));
      if (!RenderSystem.isOnRenderThreadOrInit()) {
         RenderSystem.recordRenderCall(() -> this.upload(image));
      } else {
         this.upload(image);
      }
   }

   private void upload(NativeImage image) {
      TextureUtil.prepareImage(this.getId(), image.getWidth(), image.getHeight());
      image.upload(0, 0, 0, 0, 0, image.getWidth(), image.getHeight(), false, false, false, true);
   }

   /** A imagem final, em ARGB (era o corpo do loadTexture). */
   public TextureHelper.Image compose(ResourceProvider manager) throws IOException {
      TextureHelper.Image image = TextureHelper.readImage(manager, this.textureLocation);

      for (Pair<TextureOperation, Object> p : this.transforms) {
         if (p.getKey() == TextureOperation.HUE) {
            float f;
            if (p.getValue() instanceof Number n) {
               f = n.floatValue();
            } else {
               f = Float.parseFloat(TexturePath.of(this.tx, String.valueOf(p.getValue())).formatRaw(this.args));
            }

            image = TextureHelper.hueShiftTexture(image, f);
         } else if (p.getKey() == TextureOperation.STITCH) {
            String s = TexturePath.of(this.tx, String.valueOf(p.getValue())).formatRaw(this.args);
            JsonTextureStitcher stitcher = JsonTextureStitcher.READER.read(manager, ResourceLocation.parse(s));
            image = stitcher.restitch(image);
         } else {
            ResourceLocation other = ResourceLocation.parse(TexturePath.of(this.tx, String.valueOf(p.getValue())).formatPath(this.args));
            image = TextureHelper.modifyTexture(image, TextureHelper.readImage(manager, other), p.getKey());
            this.tx.resources.add(other);
         }
      }

      return image;
   }
}
