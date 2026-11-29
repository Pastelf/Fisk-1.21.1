package com.fiskmods.heroes.common.data.var;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import java.util.List;
import net.minecraft.world.entity.Entity;

public class DataVarGrabId extends DataVarId {
   public DataVarGrabId(Integer defaultValue, SoundTrigger[] triggers, Modifier... modifiers) {
      super(defaultValue, triggers, modifiers);
   }

   @Override
   protected void onValueChanged(Entity entity, Integer prev, Integer value, SoundTrigger[] triggers, Modifier[] modifiers) {
      super.onValueChanged(entity, prev, value, triggers, modifiers);
      // STUB(port): no servidor, solta o alvo dos tentáculos (ModifierTentacles.forEach); entra com o EntityTentacle
      if (!entity.level().isClientSide) {
         Entity target = entity.level().getEntity(prev);
         List<Integer> tentacles = Vars.TENTACLES.get(entity);
      }
   }
}
