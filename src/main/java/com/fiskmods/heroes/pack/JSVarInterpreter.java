package com.fiskmods.heroes.pack;

import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.common.data.var.DataVarInterp;
import com.fiskmods.heroes.pack.js.JSScript;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import net.minecraft.world.entity.Entity;

public class JSVarInterpreter {
   private static final List<JSVarInterpreter> INTERPRETERS = new ArrayList<>();
   private final String key;
   private final boolean interpolate;
   private BiFunction<Entity, Object, ?> function;
   private boolean needsUpdate;

   private JSVarInterpreter(String key, boolean interpolate) {
      this.key = key;
      this.interpolate = interpolate;
      this.function = this.createFunc(key, interpolate);
      INTERPRETERS.add(this);
   }

   private BiFunction<Entity, Object, ?> createFunc(String key, boolean interpolate) {
      if (key.matches("^\\w+?:\\w+$|^\\w+?:dyn\\/\\w+$")) {
         DataVar<?> data = DataVar.getDataFromName(key);
         if (interpolate && data instanceof DataVarInterp) {
            DataVarInterp<?> data1 = (DataVarInterp<?>)data;
            return (e, ctx) -> data1.interpolate(e);
         } else {
            return data != null ? (e, ctx) -> data.get(e) : (e, ctx) -> null;
         }
      } else {
         JSScript script = JSScript.compileSilently(key);
         // STUB(port): o original passa JSEntity.wrap(e); a API de JS (pack/accessor) ainda não foi portada
         return script != null ? (e, ctx) -> script.bind("entity", e).bind("context", ctx).evalSilently() : (e, ctx) -> null;
      }
   }

   public Object apply(Entity entity, Object context) {
      if (this.needsUpdate) {
         this.function = this.createFunc(this.key, this.interpolate);
         this.needsUpdate = false;
      }

      return this.function.apply(entity, context);
   }

   public Object apply(Entity entity) {
      return this.apply(entity, null);
   }

   public static JSVarInterpreter create(String key, boolean interpolate) {
      return new JSVarInterpreter(key, interpolate);
   }

   public static void clear() {
      INTERPRETERS.clear();
   }

   public static void flush() {
      INTERPRETERS.forEach(t -> t.needsUpdate = true);
   }
}
