package com.fiskmods.heroes.client.pack.json.sound;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.pack.json.JsonHelper;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.pack.HeroPackEngine;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

/**
 * Eventos de som de heróis, poderes e equipamentos (mapa gatilho → sons).
 * STUB(port): só a leitura e o mapa de gatilhos. O cálculo do alcance (PackSounds/SoundRange),
 * o envio pela rede (MessageSoundDispatch) e a reprodução no cliente entram com o sistema de sons.
 */
public class SoundDispatcher {
   public static final SoundDispatcher EMPTY = new SoundDispatcher.Empty();
   protected final Map<String, SoundDispatcher.SoundData> dataOverrides = new HashMap<>();
   protected final SoundDispatcher.SoundData soundData = new SoundDispatcher.SoundData();
   private final Set<SoundTrigger> triggers = EnumSet.noneOf(SoundTrigger.class);

   public SoundDispatcher load(Map<String, Set<String>> map) {
      for (Entry<String, Set<String>> e : map.entrySet()) {
         SoundTrigger trigger;
         try {
            trigger = SoundTrigger.valueOf(e.getKey());
         } catch (IllegalArgumentException var6) {
            HeroPackEngine.warnWithPath("Unknown sound event trigger '{}'", e.getKey());
            continue;
         }

         this.addTrigger(trigger, e.getValue());
      }

      return this;
   }

   public void addTriggerOverride(String key, SoundTrigger trigger, Set<String> paths) {
      SoundDispatcher.SoundData data = this.dataOverrides.computeIfAbsent(key, k -> new SoundDispatcher.SoundData());
      this.populateData(data, trigger, paths);
   }

   protected void addTrigger(SoundTrigger trigger, Set<String> paths) {
      this.triggers.add(trigger);
      this.populateData(this.soundData, trigger, paths);
   }

   private void populateData(SoundDispatcher.SoundData data, SoundTrigger trigger, Set<String> paths) {
      data.paths.computeIfAbsent(trigger, k -> new java.util.LinkedHashSet<>()).addAll(paths);
      // STUB(port): calcula o SoundRange de cada som depois do reload (HeroPackLoader.postInit + PackSounds)
   }

   public boolean hasTrigger(SoundTrigger trigger) {
      return this.triggers.contains(trigger);
   }

   public Set<String> getSounds(SoundTrigger trigger) {
      return this.soundData.paths.getOrDefault(trigger, Set.of());
   }

   protected void dispatch(Entity entity, SoundDispatchData data) {
   }

   protected void dispatch(Level world, double x, double y, double z, SoundDispatchData data) {
   }

   public void dispatchAtEntity(Entity entity, SoundTrigger trigger, IDispatchTarget target, boolean includeSender) {
      this.dispatchAtEntity(entity, new SoundDispatchData(includeSender, trigger, target));
   }

   public void dispatchAtEntity(Entity entity, SoundDispatchData data) {
      // STUB(port): no cliente, toca e manda pro servidor conforme o SoundRange; no servidor, repassa aos jogadores perto
   }

   public void dispatchAt(Level world, double x, double y, double z, SoundTrigger trigger, IDispatchTarget target) {
      this.dispatchAt(world, x, y, z, new SoundDispatchData(trigger, target));
   }

   public void dispatchAt(Level world, double x, double y, double z, SoundDispatchData data) {
      // STUB(port): idem, numa posição
   }

   public void broadcastAtEntity(Entity entity, SoundTrigger trigger, IDispatchTarget target) {
      this.broadcastAtEntity(entity, new SoundDispatchData(trigger, target));
   }

   public void broadcastAtEntity(Entity entity, SoundDispatchData data) {
      // STUB(port): servidor → todos os jogadores que veem a entidade
   }

   protected SoundDispatcher.SoundData getData(Entity entity) {
      HeroIteration iter = HeroTracker.iter(entity);
      return iter != null && iter.soundProfile != null ? this.dataOverrides.getOrDefault(iter.soundProfile, this.soundData) : this.soundData;
   }

   public static SoundDispatcher read(JsonReader in) throws IOException {
      if (in.peek() != JsonToken.BEGIN_OBJECT) {
         in.skipValue();
         return EMPTY;
      } else {
         Map<String, Set<String>> map = new HashMap<>();
         in.beginObject();

         while (in.hasNext()) {
            if (in.peek() == JsonToken.NAME) {
               String name = in.nextName();
               Set<String> set = JsonHelper.readStringSet(in, true);
               if (set != null) {
                  map.put(name, set);
                  continue;
               }
            }

            in.skipValue();
         }

         in.endObject();
         return FiskHeroes.proxy.createSoundDispatcher(map);
      }
   }

   private static class Empty extends SoundDispatcher {
      private Empty() {
      }

      @Override
      public SoundDispatcher load(Map<String, Set<String>> map) {
         return this;
      }

      @Override
      protected void addTrigger(SoundTrigger trigger, Set<String> paths) {
      }

      @Override
      public boolean hasTrigger(SoundTrigger trigger) {
         return false;
      }
   }

   protected static class SoundData {
      /** Port: guarda os caminhos por gatilho enquanto o SoundRange (alcance de sincronização) não é portado. */
      protected final Map<SoundTrigger, Set<String>> paths = new EnumMap<>(SoundTrigger.class);
   }
}
