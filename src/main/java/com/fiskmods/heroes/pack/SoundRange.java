package com.fiskmods.heroes.pack;

import java.util.Map;

public class SoundRange {
   public static final SoundRange DEFAULT = new SoundRange(16.0F, SoundRange.Target.ALL_IN_RANGE);
   public static final SoundRange ZERO = new SoundRange(0.0F, SoundRange.Target.ONLY_SELF);
   public final float distance;
   private final boolean client;
   private final boolean others;
   private final boolean ignoreRange;

   public SoundRange(float distance, boolean client, boolean others, boolean ignoreRange) {
      this.distance = distance;
      this.client = client;
      this.others = others;
      this.ignoreRange = ignoreRange;
   }

   public SoundRange(float distance, SoundRange.Target target) {
      this(distance < 0.0F ? Float.POSITIVE_INFINITY : distance, target.client, target.others, target.ignoreRange);
   }

   public boolean shouldIgnoreRange() {
      return this.ignoreRange || Float.isInfinite(this.distance);
   }

   public boolean shouldSendToClient() {
      return this.client;
   }

   public boolean shouldSendToOthers() {
      return this.others;
   }

   public SoundRange add(SoundRange r) {
      return new SoundRange(Math.max(this.distance, r.distance), this.client || r.client, this.others || r.others, this.ignoreRange || r.ignoreRange);
   }

   public static SoundRange read(Object obj) {
      if (obj instanceof Map) {
         Map map = (Map)obj;
         SoundRange.Target t = SoundRange.Target.ALL_IN_RANGE;
         float f = 16.0F;
         if (map.containsKey("distance")) {
            Object dist = map.get("distance");
            f = dist == null ? -1.0F : Float.parseFloat(String.valueOf(dist));
         }

         if (map.containsKey("target")) {
            String s = String.valueOf(map.get("target"));

            try {
               t = SoundRange.Target.valueOf(s);
            } catch (IllegalArgumentException var6) {
               HeroPackEngine.warnWithPath("Unknown sound target '{}'", s);
            }
         }

         return new SoundRange(f, t);
      } else if (obj instanceof Number) {
         return new SoundRange(((Number)obj).floatValue(), SoundRange.Target.ALL_IN_RANGE);
      } else if (obj instanceof String) {
         return new SoundRange(Float.parseFloat(String.valueOf(obj)), SoundRange.Target.ALL_IN_RANGE);
      } else {
         return obj == null ? new SoundRange(-1.0F, SoundRange.Target.ALL) : null;
      }
   }

   public static enum Target {
      ONLY_SELF(true, false, false),
      OTHERS_IN_RANGE(false, true, false),
      ALL_IN_RANGE(true, true, false),
      ALL_OTHERS(false, true, true),
      ALL(true, true, true);

      private final boolean client;
      private final boolean others;
      private final boolean ignoreRange;

      private Target(boolean client, boolean others, boolean ignoreRange) {
         this.client = client;
         this.others = others;
         this.ignoreRange = ignoreRange;
      }
   }
}
