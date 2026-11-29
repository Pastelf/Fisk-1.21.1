package com.fiskmods.heroes.pack.js;

import java.io.IOException;
import java.io.Reader;
import javax.script.Bindings;
import javax.script.CompiledScript;
import javax.script.Invocable;
import javax.script.ScriptException;

public class JSScript {
   protected final CompiledScript script;
   public final Bindings bindings;
   private boolean requireBindings;

   private JSScript(CompiledScript script, Bindings bindings) {
      this.script = script;
      this.bindings = bindings;
   }

   public JSScript requireBindings() {
      this.requireBindings = true;
      return this;
   }

   public JSScript bind(String key, Object value) {
      this.bindings.put(key, value);
      return this;
   }

   /** Atalho do port: avalia o script e chama uma função dele. */
   public Object evalAndInvoke(String name, Object... args) throws ScriptException, NoSuchMethodException {
      this.eval();
      return this.invoke(name, args);
   }

   public Object eval() throws ScriptException {
      return this.script.eval(this.bindings);
   }

   public Object evalSilently() {
      try {
         return this.eval();
      } catch (ScriptException var2) {
         var2.printStackTrace();
         return null;
      }
   }

   public Object invoke(String name, Object... args) throws NoSuchMethodException, ScriptException {
      if (this.requireBindings) {
         this.script.getEngine().setBindings(this.bindings, 100);
      }

      return ((Invocable)this.script.getEngine()).invokeFunction(name, args);
   }

   public Object invokeSilently(String name, Object... args) {
      try {
         this.invoke(name, args);
      } catch (ScriptException | NoSuchMethodException var4) {
         var4.printStackTrace();
      }

      return null;
   }

   public <T> T getInterface(Class<T> c) {
      if (this.requireBindings) {
         this.script.getEngine().setBindings(this.bindings, 100);
      }

      return ((Invocable)this.script.getEngine()).getInterface(c);
   }

   public static JSScript compile(String script, Bindings bindings) throws ScriptException {
      return new JSScript(JSExecutor.compile(script), bindings);
   }

   public static JSScript compile(String script) throws ScriptException {
      return compile(script, JSExecutor.createBindings());
   }

   public static JSScript compileSilently(String script) {
      try {
         return compile(script);
      } catch (ScriptException var2) {
         var2.printStackTrace();
         return null;
      }
   }

   public static JSScript compile(Reader script, Bindings bindings) throws ScriptException, IOException {
      return new JSScript(JSExecutor.compile(script), bindings);
   }

   public static JSScript compile(Reader script) throws ScriptException, IOException {
      return compile(script, JSExecutor.createBindings());
   }

   public static JSScript compileSilently(Reader script) {
      try {
         return compile(script);
      } catch (IOException | ScriptException var2) {
         var2.printStackTrace();
         return null;
      }
   }
}
