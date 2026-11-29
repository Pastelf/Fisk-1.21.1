package com.fiskmods.heroes.common.data.var;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import net.minecraft.world.entity.Entity;

public class DataVarIntangible extends DataVarSoundBool {
   public DataVarIntangible(Boolean defaultValue) {
      super(defaultValue, Modifier.INTANGIBILITY);
   }

   @Override
   protected void onValueChanged(Entity entity, Boolean prev, Boolean value, SoundTrigger[] triggers, Modifier[] modifiers) {
      super.onValueChanged(entity, prev, value, triggers, modifiers);
      if (!value) {
         entity.noPhysics = false;
      }
   }
}
