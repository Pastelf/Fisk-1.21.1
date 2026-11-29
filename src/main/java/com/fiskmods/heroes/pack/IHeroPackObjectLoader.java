package com.fiskmods.heroes.pack;

import java.io.InputStream;
import java.util.concurrent.Callable;
import java.util.regex.Pattern;
import net.minecraft.resources.ResourceLocation;

public interface IHeroPackObjectLoader {
   Pattern getPattern();

   default Pattern createPattern() {
      return Pattern.compile(String.format("^assets\\/([a-z_0-9]+)\\/%s([a-z_0-9]+)\\.%s$", this.directory().replaceAll("\\/", "\\/"), this.fileExtension()));
   }

   String fileExtension();

   String directory();

   String name();

   byte index();

   void load(IHeroPack var1, ReloadContainer var2, ResourceLocation var3, String var4) throws Exception;

   void load(IHeroPack var1, ReloadContainer var2, ResourceLocation var3, Callable<InputStream> var4, AbstractHeroPackSerializer var5) throws Exception;
}
