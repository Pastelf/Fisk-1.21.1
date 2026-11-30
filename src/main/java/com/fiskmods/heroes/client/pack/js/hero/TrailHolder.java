package com.fiskmods.heroes.client.pack.js.hero;

import com.fiskmods.heroes.client.pack.json.trail.JsonTrail;
import com.fiskmods.heroes.mapper.Accessor;
import java.io.IOException;
import net.minecraft.server.packs.resources.ResourceProvider;

@Accessor("JS Renderer Resources")
public class TrailHolder extends ResourceHolder<JsonTrail> {
   public TrailHolder(String key) {
      super(key);
   }

   @Override
   protected void load(ResourceProvider manager) throws IOException {
      this.value = JsonTrail.read(manager, this.key);
   }
}
