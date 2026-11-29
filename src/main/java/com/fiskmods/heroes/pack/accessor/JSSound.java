package com.fiskmods.heroes.pack.accessor;

import com.fiskmods.heroes.mapper.Accessor;

@Accessor
public class JSSound {
   // STUB(port): era o MovingSoundEvent do cliente, que volta com os sons (Fase 5).
   private final Object sound;

   private JSSound(Object sound) {
      this.sound = sound;
   }

   public static JSSound wrap(Object sound) {
      return new JSSound(sound);
   }

   public String id() {
      // STUB(port): comportamento ainda não portado: o MovingSoundEvent volta com os sons (Fase 5).
      return null;
   }

   @Accessor.Desc("Gets the object representing additional context for this sound, or null if no such object exists.")
   public Object context() {
      // STUB(port): comportamento ainda não portado: o MovingSoundEvent volta com os sons (Fase 5).
      return null;
   }

   @Accessor.Desc("Gets the amount of time this sound has been playing for, in ticks.")
   public int ticksPlaying() {
      // STUB(port): comportamento ainda não portado: o MovingSoundEvent volta com os sons (Fase 5).
      return 0;
   }

   @Accessor.Desc("Gets the volume of this sound event represented as a decimal from 0.0-1.0, where 1.0 is full volume and 0.0 is silent.")
   public double volume() {
      // STUB(port): comportamento ainda não portado: o MovingSoundEvent volta com os sons (Fase 5).
      return 0.0;
   }

   @Accessor.Desc("Gets the pitch of this sound event represented as a decimal from 0.5-1.5, where 0.5 is 50% lower than standard pitch and 1.5 is 50% higher.")
   public double pitch() {
      // STUB(port): comportamento ainda não portado: o MovingSoundEvent volta com os sons (Fase 5).
      return 0.0;
   }

   @Accessor.Desc("Gets the range of this sound event represented as a decimal from 0.0-1.0, where 1.0 is its standard range.")
   public double range() {
      // STUB(port): comportamento ainda não portado: o MovingSoundEvent volta com os sons (Fase 5).
      return 0.0;
   }

   public double fadeProgress() {
      // STUB(port): comportamento ainda não portado: o MovingSoundEvent volta com os sons (Fase 5).
      return 0.0;
   }

   @Accessor.ParamNames({"volume"})
   public void setVolume(float volume) {
      // STUB(port): comportamento ainda não portado: o MovingSoundEvent volta com os sons (Fase 5).
   }

   @Accessor.ParamNames({"pitch"})
   public void setPitch(float pitch) {
      // STUB(port): comportamento ainda não portado: o MovingSoundEvent volta com os sons (Fase 5).
   }

   @Accessor.ParamNames({"range"})
   @Accessor.Desc("Sets the range of this sound event as a decimal percentage of its standard range.")
   public void setRange(float range) {
      // STUB(port): comportamento ainda não portado: o MovingSoundEvent volta com os sons (Fase 5).
   }
}
