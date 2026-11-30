package com.fiskmods.heroes.client.pack;

import java.io.IOException;
import net.minecraft.server.packs.resources.ResourceProvider;

public interface IHPObject<T extends IHPObject<T>> {
   default void init(ResourceProvider manager) throws IOException {
   }

   default void postInit(ResourceProvider manager) throws IOException {
   }
}
