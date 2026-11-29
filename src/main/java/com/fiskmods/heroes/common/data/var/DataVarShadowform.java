package com.fiskmods.heroes.common.data.var;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import net.minecraft.world.entity.Entity;

public class DataVarShadowform extends DataVarInvisible {
   public DataVarShadowform(Boolean defaultValue) {
      super(defaultValue, Modifier.SHADOWFORM);
   }

   @Override
   protected void onValueChanged(Entity entity, Boolean prev, Boolean value, SoundTrigger[] triggers, Modifier[] modifiers) {
      super.onValueChanged(entity, prev, value, triggers, modifiers);
      if (value && entity.onGround() && entity.isAlive()) {
         entity.setDeltaMovement(entity.getDeltaMovement().add(0.0, 0.55, 0.0));
      }
   }
}
