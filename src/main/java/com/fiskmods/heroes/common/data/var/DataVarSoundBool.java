package com.fiskmods.heroes.common.data.var;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public class DataVarSoundBool extends DataVar<Boolean> {
   public DataVarSoundBool(Boolean defaultValue, SoundTrigger[] triggers, Modifier... modifiers) {
      super(defaultValue);
      this.setListener((entity, prev, value) -> this.onValueChanged(entity, prev, value, triggers, modifiers));
   }

   public DataVarSoundBool(Boolean defaultValue, Modifier... modifiers) {
      this(defaultValue, SoundTrigger.TOGGLE, modifiers);
   }

   protected void onValueChanged(Entity entity, Boolean prev, Boolean value, SoundTrigger[] triggers, Modifier[] modifiers) {
      if (entity.level().isClientSide && entity instanceof LivingEntity) {
         SoundTrigger trigger = triggers[value ? 0 : 1];
         if (trigger != null) {
            SHHelper.dispatchSound((LivingEntity)entity, trigger, modifiers);
         }
      }
   }
}
