package com.fiskmods.heroes.client.render.effect;

import com.fiskmods.heroes.FiskHeroes;
import com.google.common.collect.Maps;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map.Entry;
import java.util.WeakHashMap;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;

/**
 * Os efeitos presos às entidades (feixes...), com o tempo de vida de cada um, desenhados no mundo.
 * Port: o RenderWorldLastEvent virou o RenderLevelStageEvent (depois das partículas, como o rastro), com a PoseStack
 * do evento levada até a posição interpolada da entidade; o lightmap e a luz padrão de itens não são mais ligados à
 * mão (os feixes usam luz cheia no RenderType). O EntityRemovedEvent (do coremod) virou o EntityLeaveLevelEvent, e o
 * WorldEvent.Load virou a saída do mundo (ClientPlayerNetworkEvent.LoggingOut). A limpeza dos mapas do TrailHandler
 * que estava aqui fica no TrailHandler.clear.
 */
public enum EffectRenderHandler {
   INSTANCE;

   private final WeakHashMap<LivingEntity, List<Effect.Entry>> entries = new WeakHashMap<>();

   public static List<Effect.Entry> get(LivingEntity anchor) {
      return INSTANCE.entries.getOrDefault(anchor, Collections.emptyList());
   }

   public static void add(LivingEntity anchor, Effect effect, int ticks) {
      INSTANCE.entries.computeIfAbsent(anchor, k -> new ArrayList<>()).add(new Effect.Entry(ticks, effect));
   }

   public static void addPersistent(LivingEntity anchor, Effect effect) {
      if (get(anchor).stream().noneMatch(e -> e.effect == effect)) {
         add(anchor, effect, -1);
      }
   }

   public static void kill(Entity anchor, Predicate<Effect.Entry> pred) {
      if (INSTANCE.entries.containsKey(anchor)) {
         INSTANCE.entries.get(anchor).removeIf(pred);
      }
   }

   public static void kill(Entity anchor, Effect.Entry entry) {
      kill(anchor, entry::equals);
   }

   @SubscribeEvent
   public void onClientTick(ClientTickEvent.Post event) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.level != null && !mc.isPaused()) {
         Maps.newHashMap(this.entries).keySet().forEach(entity -> kill(entity, t -> t.tick(entity)));
      }
   }

   @SubscribeEvent
   public void onEntityRemoved(EntityLeaveLevelEvent event) {
      if (event.getLevel().isClientSide()) {
         kill(event.getEntity(), t -> true);
      }
   }

   @SubscribeEvent
   public void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
      this.entries.clear();
   }

   @SubscribeEvent
   public void onEntityJoinWorld(EntityJoinLevelEvent event) {
      if (event.getLevel().isClientSide() && event.getEntity() instanceof net.minecraft.world.entity.player.Player) {
         this.entries.entrySet().removeIf(t -> t.getKey().getUUID().equals(event.getEntity().getUUID()));
      }
   }

   @SubscribeEvent
   public void onRenderLevelStage(RenderLevelStageEvent event) {
      if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
         return;
      }

      Minecraft mc = Minecraft.getInstance();
      if (mc.level == null || this.entries.isEmpty()) {
         return;
      }

      float partialTicks = event.getPartialTick().getGameTimeDeltaPartialTick(false);
      Vec3 camera = event.getCamera().getPosition();
      MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
      PoseStack pose = event.getPoseStack();

      for (Entry<LivingEntity, List<Effect.Entry>> e : Maps.newHashMap(this.entries).entrySet()) {
         LivingEntity anchor = e.getKey();
         if (anchor.level() == mc.level && anchor.shouldRender(camera.x, camera.y, camera.z)) {
            boolean isClientPlayer = FiskHeroes.proxy.isClientPlayer(anchor);
            boolean isFirstPerson = isClientPlayer && anchor == mc.getCameraEntity() && mc.options.getCameraType().isFirstPerson();
            double x = Mth.lerp(partialTicks, anchor.xOld, anchor.getX());
            double y = Mth.lerp(partialTicks, anchor.yOld, anchor.getY());
            double z = Mth.lerp(partialTicks, anchor.zOld, anchor.getZ());
            pose.pushPose();
            pose.translate(x - camera.x, y - camera.y, z - camera.z);
            for (Effect.Entry entry : new ArrayList<>(e.getValue())) {
               entry.effect.doRender(entry, pose, buffers, anchor, isClientPlayer, isFirstPerson, partialTicks);
            }

            pose.popPose();
         }
      }

      buffers.endBatch();
   }
}
