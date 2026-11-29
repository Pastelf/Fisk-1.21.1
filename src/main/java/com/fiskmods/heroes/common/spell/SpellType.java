package com.fiskmods.heroes.common.spell;

import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.PathJoiner;
import com.fiskmods.heroes.common.registry.FiskRegistryEntry;
import com.fiskmods.heroes.common.registry.FiskSimpleRegistry;
import net.neoforged.fml.LogicalSide;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.minecraft.locale.Language;

public class SpellType extends FiskRegistryEntry<SpellType> {
   public static final FiskSimpleRegistry<SpellType> REGISTRY = new FiskSimpleRegistry<>("fiskheroes", null);
   private static int nextOrdinal = -1;
   public static final SpellType EARTH_SWALLOWING = new SpellEarthSwallow.Type(800, "wwadsw", true);
   public static final SpellType ATMOSPHERIC = new SpellAtmospheric.Type(20, "awds", true);
   public static final SpellType DUPLICATION = new SpellDuplication.Type(1200, "adadaswad", false);
   public static final SpellType WHIP = new SpellWhip.Type(50, "wssds", true);
   public static final SpellType BLINDNESS = new SpellBlindness.Type(100, "ssda", true);
   public static final SpellType DRONES = new SpellDrones.Type(600, "dwasdsa", false);
   public final Function<SpellSet, ? extends Spell> constructor;
   public final KeySequence keySequence;
   public final int maxCooldown;
   public final int ordinal;
   public final boolean canDuplicatesUse;

   public static void register(String key, SpellType value) {
      REGISTRY.putObject(key, value);
   }

   public static SpellType getSpellFromName(String key) {
      return REGISTRY.getObject(key);
   }

   public static String getNameForSpell(SpellType value) {
      return REGISTRY.getNameForObject(value);
   }

   public SpellType(int useCooldown, String sequence, boolean duplicate, BiFunction<SpellType, SpellSet, Spell> func) {
      this.keySequence = new KeySequence(sequence);
      this.canDuplicatesUse = duplicate;
      this.maxCooldown = useCooldown;
      this.constructor = t -> func.apply(this, t);
      this.ordinal = ++nextOrdinal;
      SpellSet.ALL.add(this.constructor.apply(SpellSet.ALL));
   }

   public void registerRules(Modifier modifier, PathJoiner key, BiFunction<PathJoiner, Boolean, Rule<Float>> factory) {
      factory.apply(key.add("cooldown"), true);
   }

   public String getUnlocalizedName() {
      return "spell." + this.getName().replace(':', '.');
   }

   public String getLocalizedName() {
      return Language.getInstance().getOrDefault(this.getUnlocalizedName() + ".name");
   }

   public String getName() {
      return this.delegate.name();
   }

   @Override
   public String toString() {
      return "Spell[" + this.getName() + "]";
   }

   static {
      REGISTRY.registerAll(SpellType.class, SpellType.class);
   }
}
