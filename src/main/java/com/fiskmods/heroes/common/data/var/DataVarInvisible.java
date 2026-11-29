package com.fiskmods.heroes.common.data.var;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public class DataVarInvisible extends DataVarSoundBool {
   public DataVarInvisible(Boolean defaultValue, Modifier modifier) {
      super(defaultValue, modifier);
   }

   public DataVarInvisible(Boolean defaultValue) {
      this(defaultValue, Modifier.INVISIBILITY);
   }

   @Override
   protected void onValueChanged(Entity entity, Boolean prev, Boolean value, SoundTrigger[] triggers, Modifier[] modifiers) {
      super.onValueChanged(entity, prev, value, triggers, modifiers);
      if (!value && entity instanceof LivingEntity && !SHHelper.shouldStayInvisible((LivingEntity)entity)) {
         entity.setInvisible(false);
      }
   }
}
