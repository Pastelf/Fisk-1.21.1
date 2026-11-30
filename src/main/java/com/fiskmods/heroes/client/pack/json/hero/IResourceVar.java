package com.fiskmods.heroes.client.pack.json.hero;

import com.google.common.collect.ImmutableSet;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

/** Port: o load(TextureManager) saiu; na 1.21 a textura carrega sozinha na primeira vez que é usada. */
public interface IResourceVar {
   ResourceLocation get(Entity entity, ItemStack stack);

   ImmutableSet<ResourceLocation> getResources();
}
