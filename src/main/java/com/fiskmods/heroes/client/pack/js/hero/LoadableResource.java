package com.fiskmods.heroes.client.pack.js.hero;

import java.io.IOException;
import net.minecraft.server.packs.resources.ResourceProvider;

public abstract class LoadableResource {
   protected abstract void load(ResourceProvider manager) throws IOException;
}
