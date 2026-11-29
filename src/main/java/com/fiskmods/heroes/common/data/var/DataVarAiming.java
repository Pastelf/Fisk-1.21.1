package com.fiskmods.heroes.common.data.var;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public class DataVarAiming extends DataVar<Boolean> {
   public DataVarAiming(Boolean defaultValue, SoundTrigger[] triggers) {
      super(defaultValue);
      this.setListener((entity, prev, value) -> onValueChanged(entity, prev, value, triggers));
   }

   private static void onValueChanged(Entity entity, Boolean prev, Boolean value, SoundTrigger[] triggers) {
      if (entity.level().isClientSide && entity instanceof LivingEntity) {
         SoundTrigger trigger = triggers[value ? 0 : 1];
         if (trigger == null) {
            return;
         }

         Hero hero = HeroTracker.get(entity);
         if (hero != null && hero.getDispatcher() != null) {
            hero.dispatchSoundAtEntity((LivingEntity)entity, trigger);
         }

         // STUB(port): som de mira das armas do FiskTag (ItemFTWeapon), fora do escopo por enquanto
      }
   }
}
