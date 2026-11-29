package com.fiskmods.heroes.pack.js;

import com.fiskmods.heroes.pack.accessor.PackLoader;
import javax.script.Bindings;
import javax.script.ScriptException;

public class ExternalFile {
   private final String raw;
   private Bindings bindings;

   public ExternalFile(String raw) {
      this.raw = raw;
   }

   public Bindings instantiate() throws ScriptException {
      if (this.bindings != null) {
         return this.bindings;
      } else {
         JSScript script = JSScript.compile(this.raw).requireBindings();
         script.bind(PackLoader.class.getSimpleName(), PackLoader.INSTANCE);
         script.eval();
         return this.bindings = script.bindings;
      }
   }
}
