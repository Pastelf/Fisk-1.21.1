package com.fiskmods.heroes.common.data.var;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.util.function.TriConsumer;
import java.util.Arrays;
import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public class BeamChangeListener {
   public static TriConsumer<Entity, Boolean, Boolean> asBool(SoundTrigger[] triggers, Modifier... modifiers) {
      return (entity, prev, value) -> listen(entity, prev, value, triggers, modifiers);
   }

   public static TriConsumer<Entity, Boolean, Boolean> asBool(Modifier... modifiers) {
      return (entity, prev, value) -> listen(entity, prev, value, SoundTrigger.SHOOTS, modifiers);
   }

   public static TriConsumer<Entity, Float, Float> asFloat(SoundTrigger[] triggers, Modifier... modifiers) {
      return (entity, prev, value) -> listen(entity, prev, value, triggers, modifiers);
   }

   public static TriConsumer<Entity, Float, Float> asFloat(Modifier... modifiers) {
      return (entity, prev, value) -> listen(entity, prev, value, SoundTrigger.SHOOTS, modifiers);
   }

   public static void listen(Entity entity, Boolean prev, Boolean value, SoundTrigger[] triggers, Modifier... modifiers) {
      listen(entity, value, triggers, modifiers);
   }

   public static void listen(Entity entity, Float prev, Float value, SoundTrigger[] triggers, Modifier... modifiers) {
      if (value > 0.0F && prev <= 0.0F || value >= 1.0F && prev < 1.0F) {
         listen(entity, prev <= 0.0F, triggers, modifiers);
      }
   }

   public static <T> void listen(Entity entity, boolean result, SoundTrigger[] triggers, Modifier[] modifiers) {
      if (entity.level().isClientSide && entity instanceof LivingEntity) {
         Hero hero = HeroTracker.get(entity);
         if (hero != null) {
            SoundTrigger trigger = triggers[result ? 0 : 1];
            if (trigger != null || result) {
               if (modifiers.length == 1) {
                  hero.getEnabledModifiers((LivingEntity)entity, modifiers[0]).forEach(t -> {
                     if (trigger != null) {
                        t.dispatchSoundAtEntity(entity, trigger);
                     }

                     if (result) {
                        t.dispatchSoundAtEntity(entity, SoundTrigger.BEAM_AMBIENT);
                     }
                  });
               } else {
                  List<Modifier> list = Arrays.asList(modifiers);
                  hero.getModifierEntries().filter(t -> list.contains(t.modifier) && hero.isModifierEnabled((LivingEntity)entity, t)).forEach(t -> {
                     if (trigger != null) {
                        t.dispatchSoundAtEntity(entity, trigger);
                     }

                     if (result) {
                        t.dispatchSoundAtEntity(entity, SoundTrigger.BEAM_AMBIENT);
                     }
                  });
               }
            }
         }
      }
   }
}
