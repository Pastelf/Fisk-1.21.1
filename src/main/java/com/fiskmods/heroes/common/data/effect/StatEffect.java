package com.fiskmods.heroes.common.data.effect;

import com.fiskmods.heroes.common.registry.FiskRegistryEntry;
import com.fiskmods.heroes.common.registry.FiskRegistryNumerical;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.locale.Language;
import net.minecraft.util.StringUtil;

public class StatEffect extends FiskRegistryEntry<StatEffect> {
   public static final FiskRegistryNumerical<StatEffect> REGISTRY = new FiskRegistryNumerical<>("fiskheroes", null);
   public static final StatEffect VELOCITY_9 = new StatEffectV9(false).setIconIndex(0, 0);
   public static final StatEffect SPEED_SICKNESS = new StatEffectSpeedSickness(true).setIconIndex(1, 0);
   public static final StatEffect SPEED_DAMPENER = new StatEffect(true).setIconIndex(2, 0);
   public static final StatEffect PHASE_SUPPRESSANT = new StatEffect(true).setIconIndex(3, 0);
   public static final StatEffect ETERNIUM_WEAKNESS = new StatEffect(true).setIconIndex(4, 0);
   public static final StatEffect TUTRIDIUM_POISON = new StatEffect(true).setIconIndex(5, 0);
   public static final StatEffect FLASHBANG = new StatEffect(true).setIconIndex(0, 1);
   public static final StatEffect STEALTH = new StatEffectStealth(false).setIconIndex(1, 1);
   private final boolean negativeEffect;
   private int statusIconIndex = -1;

   public static void register(int id, String key, StatEffect value) {
      REGISTRY.addObject(id, key, value);
   }

   public static StatEffect getEffectFromName(String key) {
      return REGISTRY.getObject(key);
   }

   public static String getNameForEffect(StatEffect value) {
      return REGISTRY.getNameForObject(value);
   }

   public static int getIdFromEffect(StatEffect value) {
      return value == null ? 0 : REGISTRY.getIDForObject(value);
   }

   public static StatEffect getEffectById(int id) {
      return REGISTRY.getObjectById(id);
   }

   public StatEffect(boolean negative) {
      this.negativeEffect = negative;
   }

   protected StatEffect setIconIndex(int x, int y) {
      this.statusIconIndex = x + y * 8;
      return this;
   }

   public boolean hasStatusIcon() {
      return this.statusIconIndex >= 0;
   }

   public int getStatusIconIndex() {
      return this.statusIconIndex;
   }

   public boolean isNegative() {
      return this.negativeEffect;
   }

   public void onUpdate(LivingEntity entity, StatusEffect status) {
   }

   public boolean canRemain(LivingEntity entity, StatusEffect status) {
      return true;
   }

   public void onApplied(LivingEntity entity, StatusEffect status) {
   }

   public void onRemoved(LivingEntity entity, StatusEffect status, boolean expired) {
   }

   public String getUnlocalizedName() {
      return "statusEffect." + this.delegate.name().replace(':', '.');
   }

   public String getLocalizedName() {
      return Language.getInstance().getOrDefault(this.getUnlocalizedName());
   }

   public String getFormattedString(StatusEffect effect) {
      String s = this.getLocalizedName();
      if (effect.amplifier > 0 && effect.amplifier < 10) {
         s = s + " " + Language.getInstance().getOrDefault("enchantment.level." + (effect.amplifier + 1));
      }

      return s;
   }

   public String getDurationString(StatusEffect effect) {
      return effect.isMaxDuration() ? "**:**" : StringUtil.formatTickDuration(effect.duration, 20.0F);
   }

   public static void register() {
      register(0, "velocity_nine", VELOCITY_9);
      register(1, "speed_sickness", SPEED_SICKNESS);
      register(2, "disable_speed", SPEED_DAMPENER);
      register(3, "disable_phasing", PHASE_SUPPRESSANT);
      register(4, "flashbang", FLASHBANG);
      register(5, "eternium", ETERNIUM_WEAKNESS);
      register(6, "tutridium", TUTRIDIUM_POISON);
      register(7, "stealth", STEALTH);
   }
}
