package com.fiskmods.heroes.common.hero.power;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import net.minecraft.world.entity.Entity;

/**
 * STUB(port): versão mínima para as DataVars compilarem. A classe completa entra na camada 3.
 */
public class ModifierEntry {
   public final Modifier modifier;

   public ModifierEntry(Modifier modifier) {
      this.modifier = modifier;
   }

   public void dispatchSoundAtEntity(Entity entity, SoundTrigger trigger) {
   }
}
