package com.fiskmods.heroes.client.pack.js;

import com.fiskmods.heroes.client.pack.IHPObject;
import com.fiskmods.heroes.pack.js.JSScript;
import javax.script.ScriptException;

/** Um objeto de heropack escrito em JS (as malhas das capas): o script roda uma vez e vira a interface I. */
public abstract class JSObject<T extends JSObject<T, I>, I> implements IHPObject<T> {
   protected final JSScript script;
   public final I object;

   protected JSObject(Class<I> c, String raw) throws ScriptException {
      this.script = JSScript.compile(raw).requireBindings();
      this.script.eval();
      this.object = this.script.getInterface(c);
      if (this.object == null) {
         throw new IllegalStateException();
      }
   }
}
