package com.fiskmods.heroes.common.data.var;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public class DataVarSoundFloatToggle extends DataVarInterp<Float> {
   public DataVarSoundFloatToggle(Float defaultValue, SoundTrigger[] triggers, Modifier... modifiers) {
      super(defaultValue);
      this.setListener((entity, prev, value) -> onValueChanged(entity, prev, value, triggers, modifiers));
   }

   public DataVarSoundFloatToggle(Float defaultValue, SoundTrigger trigger, Modifier... modifiers) {
      this(defaultValue, new SoundTrigger[]{trigger, null}, modifiers);
   }

   private static void onValueChanged(Entity entity, Float prev, Float value, SoundTrigger[] triggers, Modifier[] modifiers) {
      if ((prev == 0.0F && value > 0.0F || prev == 1.0F && value < 1.0F) && entity.level().isClientSide && entity instanceof LivingEntity) {
         SoundTrigger trigger = triggers[prev < 1.0F ? 0 : 1];
         if (trigger != null) {
            SHHelper.dispatchSound((LivingEntity)entity, trigger, modifiers);
         }
      }
   }
}
