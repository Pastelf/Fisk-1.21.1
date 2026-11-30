package com.fiskmods.heroes.client.render.effect;

import com.fiskmods.heroes.client.SHRenderHooks;
import com.fiskmods.heroes.client.pack.json.trail.JsonTrail;
import com.fiskmods.heroes.client.pack.json.trail.JsonTrailLightning;
import com.fiskmods.heroes.client.render.LightningData;
import com.fiskmods.heroes.client.render.SHRenderTypes;
import com.fiskmods.heroes.common.entity.effect.EntitySpeedBlur;
import com.fiskmods.heroes.common.hero.speedster.SpeedsterHelper;
import com.fiskmods.heroes.common.hero.speedster.TrailHandler;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

/**
 * Desenha o rastro dos speedsters: os raios que ligam os pontos do rastro (lightning) e os raios em volta (flicker).
 * Port: no original era um Effect persistente desenhado no referencial da entidade (EffectRenderHandler); aqui é um
 * RenderLevelStageEvent (depois das partículas) que desenha o rastro de todo jogador que tem um, em coordenadas do
 * mundo. As posições são contadas a partir dos pés (na 1.7.10 a posição do jogador era a dos olhos), com o mesmo
 * 0,21 de folga em 3ª pessoa do original.
 * STUB(port): as partículas do rastro (JsonTrailParticles) e o vulto (JsonTrailBlur, que era o RenderSpeedBlur)
 * entram depois; os dados deles já são lidos.
 */
public enum EffectTrail {
   INSTANCE;

   @SubscribeEvent
   public void onRenderLevelStage(RenderLevelStageEvent event) {
      if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
         return;
      }

      Minecraft mc = Minecraft.getInstance();
      if (mc.level == null) {
         return;
      }

      float partialTicks = event.getPartialTick().getGameTimeDeltaPartialTick(false);
      Vec3 camera = event.getCamera().getPosition();
      MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
      PoseStack poseStack = event.getPoseStack();
      List<LivingEntity> anchors = new ArrayList<>();
      for (Map.Entry<LivingEntity, LinkedList<EntitySpeedBlur>> e : TrailHandler.trailData.entrySet()) {
         if (!e.getValue().isEmpty()) {
            anchors.add(e.getKey());
         }
      }

      for (Map.Entry<LivingEntity, List<LightningData>> e : TrailHandler.lightningData.entrySet()) {
         if (!e.getValue().isEmpty() && !anchors.contains(e.getKey())) {
            anchors.add(e.getKey());
         }
      }

      poseStack.pushPose();
      poseStack.translate(-camera.x, -camera.y, -camera.z);
      for (LivingEntity anchor : anchors) {
         if (anchor instanceof Player player && player.level() == mc.level) {
            boolean isFirstPerson = player == mc.getCameraEntity() && mc.options.getCameraType().isFirstPerson();
            this.doRender(poseStack, buffers, player, isFirstPerson, partialTicks);
         }
      }

      poseStack.popPose();
      buffers.endBatch(SHRenderTypes.LIGHTNING_GLOW);
      buffers.endBatch(SHRenderTypes.LIGHTNING_CORE);
   }

   public void doRender(PoseStack poseStack, MultiBufferSource buffers, Player player, boolean isFirstPerson, float partialTicks) {
      try {
         JsonTrail trail = SpeedsterHelper.getJsonTrail(player);
         if (trail != null) {
            float scale = player.getBbHeight() / 1.8F;
            Vec3 feet = player.getPosition(partialTicks);
            double lift = isFirstPerson ? 0.0 : 0.21F * scale;
            if (trail.lightning != null) {
               LinkedList<EntitySpeedBlur> list = TrailHandler.getTrail(player);
               JsonTrailLightning lightning = trail.lightning.get();
               if (!list.isEmpty()) {
                  float space = player.getBbHeight() / (float)lightning.getDensity().intValue();
                  float differ = lightning.getDiffer() * scale;
                  float opacity = lightning.getOpacity();
                  Vec3 color = trail.lightning.getVecColor(player);

                  for (int i = 0; i < lightning.getDensity(); i++) {
                     float yOffset = (float)i * space;
                     if (!isFirstPerson) {
                        EntitySpeedBlur blur = list.getLast();
                        EntitySpeedBlur first = list.getFirst();
                        if (blur.lightningFactor != null && first.lightningFactor != null) {
                           // Port: o Vec3.subtract do 1.7.10 era invertido (a.subtract(b) = b - a)
                           Vec3 start = feet.add(blur.getLightningPosVector(i).subtract(blur.getPosition()))
                              .add(0.0, lift + yOffset + first.getLightningOffsetY(i) * differ, 0.0);
                           Vec3 end = blur.getLightningPosVector(i).add(0.0, lift + yOffset + blur.getLightningOffsetY(i) * differ, 0.0);
                           float alphaStart = 1.0F - ((float)blur.progress + partialTicks) / (float)blur.trail.fade.intValue();
                           float alphaEnd = 1.0F - ((float)(blur.progress - 1) + partialTicks) / (float)blur.trail.fade.intValue();
                           SHRenderHooks.drawLightningLine(poseStack, buffers, start, end, 5.0F, 1.0F, color, scale, alphaStart * opacity, alphaEnd * opacity);
                        }
                     }

                     for (int j = 0; j < list.size() - 1; j++) {
                        EntitySpeedBlur prev = list.get(j);
                        EntitySpeedBlur next = list.get(j + 1);
                        if (prev.lightningFactor != null && next.lightningFactor != null) {
                           Vec3 start = prev.getLightningPosVector(i).add(0.0, lift + yOffset + prev.getLightningOffsetY(i) * differ, 0.0);
                           Vec3 end = next.getLightningPosVector(i).add(0.0, lift + yOffset + next.getLightningOffsetY(i) * differ, 0.0);
                           float alphaStart = 1.0F - ((float)prev.progress + partialTicks) / (float)prev.trail.fade.intValue();
                           float alphaEnd = 1.0F - ((float)next.progress + partialTicks) / (float)next.trail.fade.intValue();
                           SHRenderHooks.drawLightningLine(poseStack, buffers, start, end, 5.0F, 1.0F, color, scale, alphaStart * opacity, alphaEnd * opacity);
                        }
                     }
                  }
               }
            }

            if (!isFirstPerson) {
               List<LightningData> list = TrailHandler.getLightningData(player);
               if (!list.isEmpty()) {
                  float opacity = trail.flicker != null ? trail.flicker.get().getOpacity() : 1.0F;

                  for (LightningData data : list) {
                     float progress = 1.0F - ((float)data.progress + partialTicks) / 4.0F;
                     poseStack.pushPose();
                     // o original descontava os mesmos 0,21 da folga: o raio fica na altura dele contada dos pés
                     poseStack.translate(feet.x + data.pos.x, feet.y + data.pos.y, feet.z + data.pos.z);
                     SHRenderHooks.renderLightning(poseStack, buffers, data.lightning, progress * opacity);
                     poseStack.popPose();
                  }
               }
            }
         }
      } catch (Exception e) {
         e.printStackTrace();
      }
   }
}
