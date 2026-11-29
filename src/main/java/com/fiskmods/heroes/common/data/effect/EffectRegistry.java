package com.fiskmods.heroes.common.data.effect;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;

/**
 * Nomes de efeitos usados nos heropacks.
 * Port: o original tinha um mapa fixo com os efeitos do 1.7.10 (e o fiskheroes:space_breathing);
 * agora a busca vai direto no registro de efeitos, então qualquer efeito registrado vale.
 */
public class EffectRegistry {
   /** IDs numéricos dos efeitos no 1.7.10, que os heropacks antigos ainda podem usar. */
   private static final String[] LEGACY_IDS = {
      null, "speed", "slowness", "haste", "mining_fatigue", "strength", "instant_health", "instant_damage", "jump_boost", "nausea",
      "regeneration", "resistance", "fire_resistance", "water_breathing", "invisibility", "blindness", "night_vision", "hunger",
      "weakness", "poison", "wither", "health_boost", "absorption", "saturation"
   };

   public static Holder<MobEffect> get(String key) {
      if (key.indexOf(':') == -1) {
         key = "minecraft:" + key;
      }

      ResourceLocation id = ResourceLocation.tryParse(key);
      return id == null ? null : BuiltInRegistries.MOB_EFFECT.getHolder(id).orElse(null);
   }

   public static Holder<MobEffect> getLegacy(int id) {
      return id > 0 && id < LEGACY_IDS.length ? get(LEGACY_IDS[id]) : null;
   }

   /** Port: substitui o {@code Potion.id}; é o ID numérico do registro (estável enquanto o jogo roda). */
   public static int getId(Holder<MobEffect> effect) {
      return BuiltInRegistries.MOB_EFFECT.getId(effect.value());
   }

   public static Holder<MobEffect> byId(int id) {
      return BuiltInRegistries.MOB_EFFECT.getHolder(id).orElse(null);
   }
}
