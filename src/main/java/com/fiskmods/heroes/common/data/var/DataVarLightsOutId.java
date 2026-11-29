package com.fiskmods.heroes.common.data.var;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public class DataVarLightsOutId extends DataVar<Integer> {
   public DataVarLightsOutId(Integer defaultValue) {
      super(defaultValue);
      this.setListener(DataVarLightsOutId::onValueChanged);
   }

   private static void onValueChanged(Entity entity, Integer prev, Integer value) {
      // STUB(port): toca SoundTrigger.FORM no EntityShadowDome com esse id; a entidade ainda não foi portada
      if (entity.level().isClientSide && value > -1 && entity instanceof LivingEntity) {
         Entity e = entity.level().getEntity(value);
      }
   }
}
