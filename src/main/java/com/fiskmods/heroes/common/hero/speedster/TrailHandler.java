package com.fiskmods.heroes.common.hero.speedster;

import com.fiskmods.heroes.client.SHRenderHooks;
import com.fiskmods.heroes.client.pack.json.trail.JsonTrail;
import com.fiskmods.heroes.client.render.LightningData;
import com.fiskmods.heroes.common.entity.effect.EntitySpeedBlur;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.util.Phase;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * Só do cliente: os pontos do rastro (EntitySpeedBlur) e os raios em volta (LightningData) de cada entidade.
 * Port: os mapas são WeakHashMap (no original, HashMap: uma entidade que saía do mundo ficava presa nele). Os pontos
 * não são mais entidades no mundo, então são tickados aqui ({@link #onClientTick}). O EffectRenderHandler.addPersistent
 * também saiu: o EffectTrail desenha o rastro de todas as entidades que têm um.
 */
public class TrailHandler {
   public static Map<LivingEntity, LinkedList<EntitySpeedBlur>> trailData = new WeakHashMap<>();
   public static Map<LivingEntity, List<LightningData>> lightningData = new WeakHashMap<>();
   public static Map<LivingEntity, Float> traveledBlocks = new WeakHashMap<>();
   public static Map<LivingEntity, Vec3> lastPos = new WeakHashMap<>();

   public static void tick(LivingEntity entity, JsonTrail type, Phase phase, boolean variables) {
      if (phase == Phase.START) {
         if (variables) {
            Vec3 pos = entity.position();
            Vec3 prev = lastPos.get(entity);
            if (prev != null && !pos.equals(prev)) {
               float dist = traveledBlocks.getOrDefault(entity, 0.0F) + (float)pos.distanceTo(prev);
               if (dist >= entity.getBbWidth() + entity.getBbWidth() / 10.0F) {
                  LinkedList<EntitySpeedBlur> list = getTrail(entity);
                  // Port: o original lia SpeedsterHelper.getJsonTrail(entity), que nos dois chamadores (RenderPropTrail e o
                  // Velocity 9 do ClientSuitHandler) é o próprio type; usar o type evita consultar o renderer aqui.
                  EntitySpeedBlur blur = type != null ? new EntitySpeedBlur(entity, type) : new EntitySpeedBlur(entity);
                  int fade = blur.getFade();

                  while (list.size() >= fade) {
                     list.remove(0);
                  }

                  list.add(blur);
                  dist = 0.0F;
               }

               traveledBlocks.put(entity, dist);
            }

            lastPos.put(entity, pos);
         }

         if (type != null
            && type.flicker != null
            && (variables || !type.flicker.get().isConfined() && HeroTracker.has(entity))
            && Math.random() < (double)type.flicker.get().getFrequency().floatValue()) {
            SHRenderHooks.doLightningAura(entity, type);
         }
      }
   }

   public static void tickLightning(LivingEntity entity) {
      getLightningData(entity).removeIf(t -> t.tick(entity));
   }

   /** Port: era o onUpdate de cada EntitySpeedBlur no mundo; roda no fim de cada tick do cliente. */
   public static void onClientTick() {
      for (Iterator<Map.Entry<LivingEntity, LinkedList<EntitySpeedBlur>>> it = trailData.entrySet().iterator(); it.hasNext(); ) {
         Map.Entry<LivingEntity, LinkedList<EntitySpeedBlur>> e = it.next();
         for (EntitySpeedBlur blur : new ArrayList<>(e.getValue())) {
            blur.onUpdate();
         }

         if (e.getValue().isEmpty() && e.getKey().isRemoved()) {
            it.remove();
         }
      }

      // Os raios em volta são tickados pelo tick do traje (ClientSuitHandler); quem saiu do mundo não ticka mais.
      lightningData.entrySet().removeIf(e -> e.getKey().isRemoved());
   }

   /** Ao trocar de mundo ou sair dele. */
   public static void clear() {
      trailData.clear();
      lightningData.clear();
      traveledBlocks.clear();
      lastPos.clear();
   }

   public static LinkedList<EntitySpeedBlur> getTrail(LivingEntity entity) {
      return trailData.computeIfAbsent(entity, k -> new LinkedList<>());
   }

   public static List<LightningData> getLightningData(LivingEntity entity) {
      return lightningData.computeIfAbsent(entity, k -> new ArrayList<>());
   }
}
