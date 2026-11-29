package com.fiskmods.heroes.common.data.var;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public class DataVarScopeTimer extends DataVarInterp<Float> {
   public DataVarScopeTimer(Float defaultValue) {
      super(defaultValue);
      this.setListener((entity, prev, value) -> onValueChanged(entity, prev, value));
   }

   private static void onValueChanged(Entity entity, Float prev, Float value) {
      if ((prev == 0.0F && value > 0.0F || prev == 1.0F && value < 1.0F) && entity.level().isClientSide && entity instanceof LivingEntity) {
         // STUB(port): som de mira das armas do FiskTag (ItemFTWeapon), fora do escopo por enquanto
      }
   }
}
