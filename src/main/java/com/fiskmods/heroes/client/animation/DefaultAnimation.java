package com.fiskmods.heroes.client.animation;

public enum DefaultAnimation {
   SWING("PUNCH"),
   AIMING("AIM_BOW"),
   CAPS_SHIELD("BLOCK_CAPS_SHIELD"),
   CHRONOS_RIFLE("HOLD_CHRONOS_RIFLE"),
   PIZZA("HOLD_PIZZA"),
   GUNS("RELOAD_GUN"),
   CUSTOM_WEAPON("CUSTOM_WEAPON");

   public final String key;

   private DefaultAnimation(String key) {
      this.key = key;
   }

   public static DefaultAnimation get(String key) {
      for (DefaultAnimation anim : values()) {
         if (key.equals(anim.key)) {
            return anim;
         }
      }

      throw new IllegalArgumentException(String.format("Unknown default animation '%s'", key));
   }
}
