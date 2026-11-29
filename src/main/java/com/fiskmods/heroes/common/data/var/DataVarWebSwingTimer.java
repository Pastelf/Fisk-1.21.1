package com.fiskmods.heroes.common.data.var;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public class DataVarWebSwingTimer extends DataVarInterp<Float> {
   public DataVarWebSwingTimer(Float defaultValue) {
      super(defaultValue);
      this.setListener(DataVarWebSwingTimer::onValueChanged);
   }

   private static void onValueChanged(Entity entity, Float prev, Float value) {
      if (value == 1.0F && prev < 1.0F && entity.level().isClientSide && entity instanceof LivingEntity) {
         SHHelper.dispatchSound((LivingEntity)entity, SoundTrigger.SWING, Modifier.WEB_SWINGING);
      }
   }
}
