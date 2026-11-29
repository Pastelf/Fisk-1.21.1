package com.fiskmods.heroes.common.data.var;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public class DataVarId extends DataVar<Integer> {
   public DataVarId(Integer defaultValue, SoundTrigger[] triggers, Modifier... modifiers) {
      super(defaultValue);
      this.setListener((entity, prev, value) -> this.onValueChanged(entity, prev, value, triggers, modifiers));
   }

   protected void onValueChanged(Entity entity, Integer prev, Integer value, SoundTrigger[] triggers, Modifier[] modifiers) {
      if (entity.level().isClientSide && (prev == -1 || value == -1) && entity instanceof LivingEntity) {
         SoundTrigger trigger = triggers[value != -1 ? 0 : 1];
         if (trigger != null) {
            SHHelper.dispatchSound((LivingEntity)entity, trigger, modifiers);
         }
      }
   }
}
