package com.fiskmods.heroes.common.event;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.sound.PlaySoundEvent;

import java.util.concurrent.CompletableFuture;

/**
 * Só do cliente; registrado no barramento do jogo pelo FiskHeroesClient.
 * STUB(port): por enquanto só a parte da câmera lenta (tick rate do cliente e o tom dos sons). O resto do
 * ClientEventHandler (telas, botão do servidor do Fisk, sons da Lua, sons dos heropacks...) entra depois.
 */
public enum ClientEventHandler {
   INSTANCE;

   private final Minecraft mc = Minecraft.getInstance();

   /**
    * Era o TickrateHandler.onClientTick, que calculava o ritmo do cliente e mexia no Timer por reflexão.
    * Port: o timer do cliente já segue o tick rate do mundo (vem do servidor); aqui só guardamos o valor para quem usa.
    */
   @SubscribeEvent
   public void onClientTick(ClientTickEvent.Post event) {
      if (this.mc.isPaused() || this.mc.level == null) {
         TickrateHandler.clientTickrate = 20.0F;
      } else {
         TickrateHandler.clientTickrate = this.mc.level.tickRateManager().tickrate();
      }
   }

   /** Em câmera lenta, os sons comuns ficam mais graves na mesma proporção. */
   @SubscribeEvent
   public void onPlaySound(PlaySoundEvent event) {
      if (this.mc.level != null && this.mc.player != null) {
         // STUB(port): na Lua (ModDimensions.MOON_ID, Fase 6) os sons eram cortados.
         SoundInstance sound = event.getSound();
         // Port: PositionedSoundRecord virou SimpleSoundInstance.
         if (sound != null && sound.getClass() == SimpleSoundInstance.class) {
            float pitchMultiplier = TickrateHandler.clientTickrate / 20.0F;
            // STUB(port): o som random_batfish perto de uma placa "bAtFiSh" (PositionedSoundSarcastic) volta com os sons do mod.
            if (TickrateHandler.clientTickrate != 20.0F) {
               event.setSound(new SlowedSound(sound, pitchMultiplier));
            }
         }
      }
   }

   /**
    * Port: o original recriava o som como SoundSH com o tom multiplicado. Na 1.21 o tom final só existe depois do
    * resolve (vem do sounds.json), então o som é embrulhado e só o getPitch muda.
    */
   private static class SlowedSound implements SoundInstance {
      private final SoundInstance sound;
      private final float pitchMultiplier;

      SlowedSound(SoundInstance sound, float pitchMultiplier) {
         this.sound = sound;
         this.pitchMultiplier = pitchMultiplier;
      }

      @Override
      public ResourceLocation getLocation() {
         return this.sound.getLocation();
      }

      @Override
      public WeighedSoundEvents resolve(SoundManager manager) {
         return this.sound.resolve(manager);
      }

      @Override
      public Sound getSound() {
         return this.sound.getSound();
      }

      @Override
      public SoundSource getSource() {
         return this.sound.getSource();
      }

      @Override
      public boolean isLooping() {
         return this.sound.isLooping();
      }

      @Override
      public boolean isRelative() {
         return this.sound.isRelative();
      }

      @Override
      public int getDelay() {
         return this.sound.getDelay();
      }

      @Override
      public float getVolume() {
         return this.sound.getVolume();
      }

      @Override
      public float getPitch() {
         return this.sound.getPitch() * this.pitchMultiplier;
      }

      @Override
      public double getX() {
         return this.sound.getX();
      }

      @Override
      public double getY() {
         return this.sound.getY();
      }

      @Override
      public double getZ() {
         return this.sound.getZ();
      }

      @Override
      public Attenuation getAttenuation() {
         return this.sound.getAttenuation();
      }

      @Override
      public boolean canStartSilent() {
         return this.sound.canStartSilent();
      }

      @Override
      public boolean canPlaySound() {
         return this.sound.canPlaySound();
      }

      @Override
      public CompletableFuture<AudioStream> getStream(SoundBufferLibrary soundBuffers, Sound sound, boolean looping) {
         return this.sound.getStream(soundBuffers, sound, looping);
      }
   }
}
