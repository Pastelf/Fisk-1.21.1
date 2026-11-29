package com.fiskmods.heroes.common.data.var;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public class DataVarLightsOut extends DataVar<Boolean> {
   public DataVarLightsOut(Boolean defaultValue) {
      super(defaultValue);
      this.setListener(DataVarLightsOut::onValueChanged);
   }

   private static void onValueChanged(Entity entity, Boolean prev, Boolean value) {
      if (entity.level().isClientSide && (value || Vars.LIGHTSOUT_ID.get(entity) == -1) && entity instanceof LivingEntity) {
         SHHelper.dispatchSound((LivingEntity)entity, value ? SoundTrigger.CAST : SoundTrigger.CAST_FAIL, Modifier.SHADOWDOME);
      }
   }
}
