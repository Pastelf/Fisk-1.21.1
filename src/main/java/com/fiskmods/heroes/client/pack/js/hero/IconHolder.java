package com.fiskmods.heroes.client.pack.js.hero;

import com.fiskmods.heroes.mapper.Accessor;
import java.io.IOException;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceProvider;

/**
 * As duas camadas de um ícone animado (o fogo dos boosters): "%s" na chave vira 0 e 1, de textures/icons/.
 * Port: no 1.7.10 os ícones iam para um atlas próprio (IconTextureMap) e o holder guardava os IIcons. Na 1.21 eles
 * entram no atlas de blocos (assets/minecraft/atlases/blocks.json, com o prefixo icons/), e o holder guarda só os
 * nomes dos sprites: quem desenha procura no atlas (e, sem o sprite, usa o fogo do vanilla, como o original). Assim
 * esta classe não toca nas classes de textura do cliente, que o servidor dos GameTests não carrega.
 */
@Accessor("JS Renderer Resources")
public class IconHolder extends ResourceHolder<ResourceLocation[]> {
   public IconHolder(String key) {
      super(key);
   }

   @Accessor.Hide
   public ResourceLocation[] getSprites() {
      return this.value;
   }

   @Override
   protected void load(ResourceProvider manager) throws IOException {
      this.value = new ResourceLocation[2];
      for (int i = 0; i < 2; i++) {
         ResourceLocation name = ResourceLocation.tryParse(String.format(this.key, i));
         this.value[i] = name != null ? name.withPrefix("icons/") : null;
      }

      if (this.value[0] == null || this.value[1] == null) {
         this.value = null;
      }
   }
}
