package com.fiskmods.heroes.client.pack.js.hero;

import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.util.Phase;
import java.io.IOException;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraft.world.entity.LivingEntity;

public abstract class TickableResource extends InitializableResource {
   protected abstract void tick(LivingEntity entity, HeroIteration iter, int slot, Phase phase);

   @Override
   protected void load(ResourceProvider manager) throws IOException {
   }
}
