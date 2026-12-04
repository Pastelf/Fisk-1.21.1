package com.fiskmods.heroes.client.pack.js.hero;

import com.fiskmods.heroes.client.pack.json.particles.JsonParticles;
import com.fiskmods.heroes.mapper.Accessor;
import java.io.IOException;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceProvider;

@Accessor("JS Renderer Resources")
public class ParticleHolder extends ResourceHolder<JsonParticles> {
   public ParticleHolder(String key) {
      super(key);
   }

   @Override
   protected void load(ResourceProvider manager) throws IOException {
      this.value = JsonParticles.READER.read(manager, ResourceLocation.parse(this.key));
   }
}
