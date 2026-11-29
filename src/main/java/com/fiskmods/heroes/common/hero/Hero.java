package com.fiskmods.heroes.common.hero;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.predicate.DataPredicate;
import com.fiskmods.heroes.common.registry.FiskRegistryEntry;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/**
 * STUB(port): versão mínima, só com o que o sistema de DataVars usa. A classe completa entra na camada 5.
 */
public class Hero extends FiskRegistryEntry<Hero> {
   public static Hero getHeroFromName(String key) {
      return null;
   }

   public String getName() {
      return String.valueOf(this.getRegistryName());
   }

   public Object getDispatcher() {
      return null;
   }

   public final void dispatchSoundAtEntity(Entity entity, SoundTrigger trigger) {
   }

   public final void dispatchSound(LivingEntity entity, SoundTrigger trigger, Modifier modifier) {
   }

   public final void dispatchSound(LivingEntity entity, SoundTrigger trigger, Modifier... modifiers) {
   }

   public final Stream<ModifierEntry> getModifierEntries() {
      return Stream.empty();
   }

   public final Stream<ModifierEntry> getEnabledModifiers(LivingEntity entity, Modifier modifier, Predicate<ModifierEntry> p) {
      return Stream.empty();
   }

   public final Stream<ModifierEntry> getEnabledModifiers(LivingEntity entity, Modifier modifier) {
      return Stream.empty();
   }

   public final ModifierEntry getEnabledModifier(LivingEntity entity, Modifier modifier, Predicate<ModifierEntry> p) {
      return null;
   }

   public final ModifierEntry getEnabledModifier(LivingEntity entity, Modifier modifier) {
      return null;
   }

   public final boolean hasEnabledModifier(LivingEntity entity, Modifier modifier) {
      return false;
   }

   public boolean hasProperty(LivingEntity entity, Hero.Property property) {
      return false;
   }

   public Object modifyRuleValue(LivingEntity entity, com.fiskmods.heroes.common.config.Rule<?> rule, Object value) {
      return value;
   }

   public boolean isModifierEnabled(LivingEntity entity, ModifierEntry modifier) {
      return false;
   }

   public static enum Property implements DataPredicate {
      MASK_TOGGLE(0, 0, Vars.MASK_OPEN),
      BREATHE_SPACE(2, 0);

      public final DataVar<Boolean> dataHook;
      public final int iconIndex;

      private Property(int iconX, int iconY, DataVar<Boolean> data) {
         this.iconIndex = iconX + iconY * 5;
         this.dataHook = data;
      }

      private Property(int iconX, int iconY) {
         this(iconX, iconY, null);
      }

      @Override
      public boolean test(LivingEntity entity, HeroIteration iter) {
         return iter != null && iter.hero.hasProperty(entity, this);
      }
   }
}
