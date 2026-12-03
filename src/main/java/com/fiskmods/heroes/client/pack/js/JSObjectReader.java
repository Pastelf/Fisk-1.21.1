package com.fiskmods.heroes.client.pack.js;

import com.fiskmods.heroes.client.pack.HPObjectReader;
import com.fiskmods.heroes.util.function.HandledFunction;
import java.io.BufferedReader;
import java.io.Reader;
import java.util.stream.Collectors;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceProvider;

/** Lê os objetos de heropack em JS (.js). Port: o FileHelper.readLines juntava as linhas com "\n", como aqui. */
public class JSObjectReader<T extends JSObject<T, ?>> extends HPObjectReader<T> {
   private final HandledFunction<String, T, Exception> constructor;

   public JSObjectReader(HandledFunction<String, T, Exception> constr, String name, String dir) {
      super(name, dir);
      this.constructor = constr;
   }

   @Override
   protected String getFileType() {
      return "js";
   }

   @Override
   protected T constructObj(ResourceProvider manager, Reader reader, ResourceLocation location) throws Exception {
      return this.constructor.apply(new BufferedReader(reader).lines().collect(Collectors.joining("\n")));
   }
}
