package com.fiskmods.heroes.client.pack.json.hero;

import com.google.common.collect.ImmutableSet;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

public class ResourceVar implements IResourceVar {
   public final String path;
   public final ResourceLocation resource;

   public ResourceVar(String texture, String textureDir) {
      this.path = texture;
      this.resource = ResourceLocation.parse(TexturePath.format(texture, textureDir));
   }

   @Override
   public ResourceLocation get(Entity entity, ItemStack stack) {
      return this.resource;
   }

   @Override
   public ImmutableSet<ResourceLocation> getResources() {
      return ImmutableSet.of(this.resource);
   }

   // STUB(port): read(JsonReader) era do formato antigo de renderer em JSON (JsonHeroRenderer), que nenhum herói do mod usa.
}
