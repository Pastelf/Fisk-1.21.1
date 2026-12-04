package com.fiskmods.heroes.client.render.effect;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.CameraHandler;
import com.fiskmods.heroes.client.SHResourceHandler;
import com.fiskmods.heroes.client.animation.GLProxy;
import com.fiskmods.heroes.client.model.ModelHelper;
import com.fiskmods.heroes.client.pack.js.hero.BeamConstlnHolder;
import com.fiskmods.heroes.client.pack.js.hero.HolderAccess;
import com.fiskmods.heroes.client.pack.json.beam.BeamAspect;
import com.fiskmods.heroes.client.pack.json.beam.JsonBeam;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.pack.json.particles.JsonParticles;
import com.fiskmods.heroes.client.pack.json.particles.ParticleEmitter;
import com.fiskmods.heroes.client.particle.SHParticlesClient;
import com.fiskmods.heroes.client.render.Mocap;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.client.render.hero.property.AbstractRenderPropBeam;
import com.fiskmods.heroes.client.render.hero.property.BeamRenderData;
import com.fiskmods.heroes.client.render.hero.property.RenderPropCameraShake;
import com.fiskmods.heroes.client.render.hero.property.RenderPropChargedBeam;
import com.fiskmods.heroes.client.render.hero.property.RenderPropColdGun;
import com.fiskmods.heroes.client.render.hero.property.RenderPropEnergyProj;
import com.fiskmods.heroes.client.render.hero.property.RenderPropHeatVision;
import com.fiskmods.heroes.common.Matrix;
import com.fiskmods.heroes.common.data.var.DataVarInterp;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.predicate.DataPredicate;
import com.fiskmods.heroes.pack.accessor.entity.JSEntity;
import com.fiskmods.heroes.util.SHClientUtils;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.function.Supplier;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * Os feixes contínuos (visão de calor, projeção de energia, raio carregado, arma de gelo), desenhados dos olhos ou da
 * parte do corpo até onde o raio acertou (HEAT_VISION_LENGTH).
 * Port:
 * - A altura dos olhos: no 1.7.10 a posição do jogador no cliente já era a dos olhos e o Vectors.getOffset
 *   compensava; na 1.21 a origem é sempre os pés, então o deslocamento é o getEyeHeight.
 * - O renderArmPitch/renderArmYaw do jogador viraram o xBob/yBob do LocalPlayer.
 * - Em 1ª pessoa, o CameraHandler.orient(GLProxy) (que rodava o feixe junto com o tremor da câmera) virou os mesmos
 *   giros do tremor (CameraHandler.getShake) aplicados na PoseStack.
 * STUB(port): o COLD_BEAM depende da arma de gelo (ModItems.coldGun, Fase 6) e nunca liga por enquanto.
 */
public enum EffectBeam implements Effect {
   HEAT_VISION(Modifier.HEAT_VISION, Vars.HEAT_VISION_TIMER, SHResourceHandler::getHeatVisionBeam, RenderPropHeatVision.class),
   ENERGY_PROJ(Modifier.ENERGY_PROJECTION, Vars.ENERGY_PROJECTION_TIMER, SHResourceHandler::getEnergyProjBeam, RenderPropEnergyProj.class),
   CHARGED_BEAM(Modifier.CHARGED_BEAM, Vars.BEAM_SHOOTING_TIMER, SHResourceHandler::getChargedBeam, RenderPropChargedBeam.class),
   COLD_BEAM(EffectBeam::isUsingColdGun, Vars.GUN_SHOOTING_TIMER, SHResourceHandler::getEnergyManipBeam, RenderPropColdGun.class, BeamRenderData.COLD_GUN);

   public static final BeamRenderData DEFAULT_DATA;
   private final DataPredicate predicate;
   private final DataVarInterp<Float> data;
   private final Supplier<JsonBeam> fallback;
   private final BeamRenderData defaultData;
   private final Class<? extends AbstractRenderPropBeam> propClass;

   private EffectBeam(
      DataPredicate pred, DataVarInterp<Float> data, Supplier<JsonBeam> fallback, Class<? extends AbstractRenderPropBeam> effect, BeamRenderData defaultData
   ) {
      this.predicate = pred;
      this.fallback = fallback;
      this.propClass = effect;
      this.data = data;
      this.defaultData = defaultData;
   }

   private EffectBeam(DataPredicate pred, DataVarInterp<Float> data, Supplier<JsonBeam> fallback, Class<? extends AbstractRenderPropBeam> effect) {
      this(pred, data, fallback, effect, null);
   }

   @Override
   public void doRender(Effect.Entry e, PoseStack pose, MultiBufferSource buffers, LivingEntity anchor, boolean isClientPlayer, boolean isFirstPerson, float partialTicks) {
      float timer = this.data.interpolate(anchor, partialTicks);
      if (timer > 0.0F) {
         HeroIteration iter = HeroTracker.iter(anchor);
         float headYaw = Mth.lerp(partialTicks, anchor.yHeadRotO, anchor.yHeadRot);
         float time = (float)anchor.tickCount + partialTicks;
         double range = Vars.HEAT_VISION_LENGTH.interpolate(anchor, partialTicks);
         double yOffset = isFirstPerson ? anchor.getEyeHeight() : anchor.getEyeHeight(net.minecraft.world.entity.Pose.STANDING);
         float pitch = Mth.lerp(partialTicks, anchor.xRotO, anchor.getXRot());
         float scale = Vars.SCALE.interpolate(anchor, partialTicks);
         PartPose[] biped = null;
         Matrix m = null;
         if (isFirstPerson) {
            LocalPlayer player = (LocalPlayer)anchor;
            pitch -= (pitch - Mth.lerp(partialTicks, player.xBobO, player.xBob)) * 0.1F;
         } else {
            yOffset -= (double)(0.21F * Mocap.height(anchor) / 1.8F);
            biped = ModelHelper.getModel(anchor);
            Mocap.setup(anchor, m = new Matrix(), scale, partialTicks);
         }

         pose.pushPose();
         pose.translate(0.0F, (float)yOffset, 0.0F);
         BeamRenderData defData = this.defaultData == null ? DEFAULT_DATA : this.defaultData;
         scale /= 16.0F;

         for (BeamRenderData data : AbstractRenderPropBeam.getAll(iter, anchor, this.propClass, defData)) {
            JsonBeam type = data.getBeamType() == null ? this.fallback.get() : data.getBeamType();
            if (type != null) {
               BodyPart anchorPart = data.hasAnchor() ? data.getAnchor() : defData.getAnchor();
               float yaw;
               if (isFirstPerson) {
                  LocalPlayer player = (LocalPlayer)anchor;
                  yaw = Mth.lerp(partialTicks, anchor.yRotO, anchor.getYRot());
                  yaw -= (yaw - Mth.lerp(partialTicks, player.yBobO, player.yBob)) * 0.1F;
               } else if (!data.hasAnchor() && !data.isBodyAnchored()) {
                  yaw = headYaw;
               } else {
                  yaw = Mth.lerp(partialTicks, anchor.yBodyRotO, anchor.yBodyRot);
               }

               pose.pushPose();
               pose.mulPose(Axis.YP.rotationDegrees(-yaw));
               if (isFirstPerson || !data.hasAnchor() && !data.isBodyAnchored()) {
                  pose.mulPose(Axis.XP.rotationDegrees(pitch));
               }

               if (isFirstPerson) {
                  orientCamera(pose, anchor, iter);
               }

               this.renderBeams(pose, buffers, anchor, type, data, m, biped, anchorPart, headYaw, yaw, pitch, range, timer, time, scale, partialTicks, isClientPlayer, isFirstPerson);
               pose.popPose();
            }
         }

         pose.popPose();
      }
   }

   /** Era o CameraHandler.orient(GLProxy.RENDER, partialTicks): só o tremor da câmera, nos eixos Z, Y e X. */
   private static void orientCamera(PoseStack pose, LivingEntity anchor, HeroIteration iter) {
      if (iter != null) {
         GLProxy gl = GLProxy.render(pose);
         for (RenderPropCameraShake shake : HeroRenderer.get(iter, anchor).getProps(RenderPropCameraShake.class, anchor)) {
            float[] angles = CameraHandler.getShake(shake, SHClientUtils.getMotion(anchor).length(), anchor.tickCount);
            if (angles != null) {
               gl.rotate(angles[0], 0.0, 0.0, 1.0);
               gl.rotate(angles[1], 0.0, 1.0, 0.0);
               gl.rotate(angles[2], 1.0, 0.0, 0.0);
            }
         }
      }
   }

   private void renderBeams(
      PoseStack pose,
      MultiBufferSource buffers,
      LivingEntity anchor,
      JsonBeam type,
      BeamRenderData data,
      Matrix m,
      PartPose[] biped,
      BodyPart anchorPart,
      float headYaw,
      float yaw,
      float pitch,
      double range,
      float alpha,
      float time,
      float scale,
      float partialTicks,
      boolean isClientPlayer,
      boolean isFirstPerson
   ) {
      for (BeamAspect aspect : type.aspects) {
         aspect.renderer.preRender(pose, false);

         for (BeamConstlnHolder.Beam beam : data.getBeams()) {
            Vector3f offset = HolderAccess.getOffset(beam, isFirstPerson);
            Vec3 src;
            Vec3 dst;
            if (isFirstPerson) {
               dst = new Vec3(0.0, 0.0, range);
               if (data.hasAnchor()) {
                  src = new Vec3((double)(offset.x * scale), (double)(-offset.y * scale), (double)(-offset.z * scale));
               } else {
                  src = new Vec3((double)(offset.x * scale), (double)(offset.y * scale - 0.2F), (double)(offset.z * scale - 0.2F));
               }
            } else {
               dst = new Vec3(0.0, (double)(4.0F * scale * (1.0F - Math.abs(pitch) / 90.0F)), range);
               if (data.hasAnchor()) {
                  BodyPart part = HolderAccess.getAnchor(beam);
                  src = Mocap.orient(anchor, biped, part == null ? anchorPart : part, offset, m, 0.0F, scale, isClientPlayer);
               } else {
                  src = new Vec3((double)(offset.x * scale), (double)(offset.y * scale), (double)((offset.z + 4.0F) * scale));
                  if (!isClientPlayer && anchor.isShiftKeyDown()) {
                     src = src.subtract(0.0, (double)(2.0F * scale), 0.0);
                  }
               }

               if (data.hasAnchor() || data.isBodyAnchored()) {
                  dst = dst.xRot(-((float)Math.toRadians((double)pitch))).yRot((float)Math.toRadians((double)(yaw - headYaw)));
               }
            }

            aspect.renderer
               .render(
                  pose,
                  buffers,
                  anchor,
                  beam.size,
                  aspect.scale,
                  beam.seed,
                  src,
                  dst,
                  data.getColor(),
                  alpha * aspect.opacityStart,
                  alpha * aspect.opacityEnd,
                  1.0F,
                  1.0F,
                  time,
                  scale,
                  isClientPlayer,
                  isFirstPerson,
                  partialTicks
               );
         }

         aspect.renderer.postRender(pose, false);
      }
   }

   @Override
   public void onUpdate(Effect.Entry e, LivingEntity anchor) {
      if (this.data.interpolate(anchor) == 0.0F || !this.predicate.test(anchor, HeroTracker.iter(anchor))) {
         e.markForDeletion();
      }
   }

   /**
    * As partículas no ponto de impacto do raio (o emissor da propriedade do feixe), viradas para quem atira.
    * Port: era o IBeamModifier.doParticles (com @SideOnly); o modifier pede pelo proxy (spawnBeamParticles).
    */
   public void doParticles(LivingEntity entity, HitResult mop, float scale) {
      if (mop != null && mop.getType() != HitResult.Type.MISS) {
         JSEntity e = JSEntity.wrap(entity);
         Vec3 hit = mop.getLocation();
         float yaw = (float)Math.toRadians((double)entity.getYRot());
         float pitch = (float)Math.toRadians((double)entity.getXRot());

         for (BeamRenderData data : AbstractRenderPropBeam.getAll(HeroTracker.iter(entity), entity, this.propClass, DEFAULT_DATA)) {
            try {
               JsonParticles particles = data.getParticles();
               if (particles != null) {
                  for (ParticleEmitter emitter : particles.emitters) {
                     if (emitter.condition.get(e, false)) {
                        int amount = emitter.amount.get(false);
                        float[] off = emitter.offset.get(false);
                        float[] mot = emitter.motion.get(false);
                        float[] randOff = emitter.randOffset.get(false);
                        float[] randMot = emitter.randMotion.get(false);
                        Vec3 offset = new Vec3((double)off[0], (double)off[1], (double)off[2]);
                        Vec3 motion = new Vec3((double)mot[0], (double)mot[1], (double)mot[2]);

                        for (int i = 0; i < amount; i++) {
                           Vec3 p = offset.add(
                              (Math.random() * 2.0 - 1.0) * (double)randOff[0],
                              (Math.random() * 2.0 - 1.0) * (double)randOff[1],
                              (Math.random() * 2.0 - 1.0) * (double)randOff[2]
                           );
                           Vec3 m = motion;
                           p = p.xRot(pitch).yRot(-yaw).scale((double)scale).add(hit);
                           if (!emitter.isRGB) {
                              m = motion.add(
                                    (Math.random() * 2.0 - 1.0) * (double)randMot[0],
                                    (Math.random() * 2.0 - 1.0) * (double)randMot[1],
                                    (Math.random() * 2.0 - 1.0) * (double)randMot[2]
                                 )
                                 .xRot(pitch)
                                 .yRot(-yaw)
                                 .scale((double)scale);
                           }

                           SHParticlesClient.scale(emitter.constructor.create(entity.level(), p.x, p.y, p.z, m.x, m.y, m.z), scale);
                        }
                     }
                  }
               }
            } catch (Exception ex) {
               FiskHeroes.LOGGER.error("Erro nas partículas de impacto do feixe {}", this, ex);
            }
         }
      }
   }

   private static boolean isUsingColdGun(LivingEntity e, HeroIteration h) {
      return false; // STUB(port): ModItems.coldGun (Fase 6)
   }

   static {
      BeamConstlnHolder.Beam b1 = new BeamConstlnHolder.Beam(2.2F, -3.3F, -4.0F, 1.0F, 0.5F);
      BeamConstlnHolder.Beam b2 = new BeamConstlnHolder.Beam(-2.2F, -3.3F, -4.0F, 1.0F, 0.5F);
      b1.firstPerson = new Vector3f(2.2F, 0.0F, 2.0F);
      b2.firstPerson = new Vector3f(-2.2F, 0.0F, 2.0F);
      DEFAULT_DATA = new BeamRenderData(ImmutableList.of(b1, b2), SHRenderHelper.RED, BodyPart.HEAD);
   }
}
