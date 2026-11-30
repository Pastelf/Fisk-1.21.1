package com.fiskmods.heroes.client.pack.js.hero;

public abstract class InitializableResource extends LoadableResource {
   protected boolean init;

   protected void assertInit(String s) {
      if (this.init) {
         throw new IllegalStateException(s + "() cannot be called outside init()!");
      }
   }
}
