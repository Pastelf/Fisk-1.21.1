package com.fiskmods.heroes.pack.accessor;

import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.mapper.Accessor;

@Accessor
public class JSModifier {
   private final ModifierEntry entry;

   private JSModifier(ModifierEntry entry) {
      this.entry = entry;
   }

   public static JSModifier wrap(ModifierEntry entry) {
      return new JSModifier(entry);
   }

   @Accessor.Desc("Gets the power to which this modifier belongs.")
   public JSPower power() {
      return JSPower.wrap(this.entry.getPower());
   }

   @Accessor.Desc("Gets the registry name of this modifier.")
   public String name() {
      return this.entry.modifier.getName();
   }

   @Accessor.Desc("Gets the associated id assigned to this modifier using bar notation (domain:name|id), or the registry name if it does not have one.")
   public String id() {
      return this.entry.id;
   }

   @Accessor.ParamNames({"key"})
   @Accessor.ParamDescs({"The name of the property"})
   @Accessor.Desc("Gets for this modifier the value associated with the specified modifier property.")
   public Object getProperty(String key) {
      return this.entry.get(PowerProperty.get(key));
   }

   @Override
   public String toString() {
      return this.name();
   }

   @Override
   public boolean equals(Object obj) {
      return obj instanceof String ? ((String)obj).equals(this.name()) : false;
   }
}
