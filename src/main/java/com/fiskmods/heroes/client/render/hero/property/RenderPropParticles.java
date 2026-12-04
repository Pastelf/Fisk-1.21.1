package com.fiskmods.heroes.client.render.hero.property;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.model.ModelHelper;
import com.fiskmods.heroes.client.pack.js.hero.HolderAccess;
import com.fiskmods.heroes.client.pack.js.hero.ParticleHolder;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.pack.json.particles.JsonParticles;
import com.fiskmods.heroes.client.pack.json.particles.ParticleEmitter;
import com.fiskmods.heroes.client.particle.SHParticlesClient;
import com.fiskmods.heroes.client.render.Mocap;
import com.fiskmods.heroes.common.Matrix;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.mapper.Accessor;
import com.fiskmods.heroes.pack.accessor.entity.JSEntity;
import com.fiskmods.heroes.util.Phase;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * Solta as partículas de um emissor (models/particles/emitters) em volta do herói, presas a uma parte do corpo: a
 * fumaça dos propulsores do Falcão e do Homem de Ferro, o gelo da Nevasca, o brilho do Harbinger...
 * Port: as contas (que tocam no modelo do cliente) ficam na classe {@link Emitter}, só do cliente, porque o servidor
 * carrega as propriedades. A posição de partida em 3ª pessoa é a dos pés mais a altura dos olhos em pé, menos os 0,21 do
 * original, como no EffectBeam (no 1.7.10 a posição do jogador no cliente já era a dos olhos); o setup da matriz é o
 * {@link Mocap#setup}. O RenderPropParticles.tick (o mesmo laço para todas as propriedades de uma vez) não era chamado
 * por ninguém e ficou de fora; o Effect (o formato antigo em JSON) também.
 * STUB(port): o balanço na teia no setup (rotateWebSwing), com as teias da Fase 6.
 */
public class RenderPropParticles extends HeroRenderProp {
   private ParticleHolder particleHolder;

   @Accessor.ParamNames({"particles"})
   @Accessor.ParamDescs({"The particle emitter resource object"})
   @Accessor.Desc("Sets the particle emitter to use.")
   public HeroRenderProp setParticles(ParticleHolder obj) {
      this.particleHolder = obj;
      return this;
   }

   /** O emissor carregado, ou null. */
   public JsonParticles getParticles() {
      return this.particleHolder != null ? HolderAccess.get(this.particleHolder) : null;
   }

   @Override
   void onClientTick(LivingEntity entity, HeroIteration iter, int slot, Phase phase) {
      if (phase == Phase.START && this.particleHolder != null && (slot < 0 || slot == iter.hero.getCorePieceOfSet()) && this.isActive(entity)) {
         Emitter.tick(this, entity);
      }
   }

   /** O desenho, só do cliente. */
   public static class Emitter {
      static void tick(RenderPropParticles prop, LivingEntity entity) {
         JsonParticles particles = prop.getParticles();
         if (particles == null) {
            return;
         }

         boolean isClientPlayer = FiskHeroes.proxy.isClientPlayer(entity);
         boolean isFirstPerson = isClientPlayer && SHParticlesClient.isFirstPerson();
         float scale = Vars.SCALE.get(entity);
         if (!isClientPlayer || !isFirstPerson || scale >= 1.0F) {
            Vec3 pos;
            PartPose[] biped = null;
            Matrix m = null;
            if (isFirstPerson) {
               pos = entity.getEyePosition();
            } else {
               pos = entity.position().add(0.0, (double)(entity.getEyeHeight(Pose.STANDING) - 0.21F * Mocap.height(entity) / 1.8F), 0.0);
               biped = ModelHelper.getModel(entity);
               Mocap.setup(entity, m = new Matrix(), scale, 1.0F);
            }

            try {
               doParticles(particles, entity, JSEntity.wrap(entity), pos, biped, m, scale, isClientPlayer, isFirstPerson);
            } catch (Exception e) {
               FiskHeroes.LOGGER.error("Erro nas partículas do emissor {}", prop.particleHolder.key, e);
            }
         }
      }

      static void doParticles(
         JsonParticles particles, LivingEntity entity, JSEntity e, Vec3 pos, PartPose[] biped, Matrix m, float scale, boolean isClientPlayer, boolean isFirstPerson
      ) throws Exception {
         for (ParticleEmitter emitter : particles.emitters) {
            if (emitter.condition.get(e, isFirstPerson)) {
               int amount = emitter.amount.get(isFirstPerson);
               int mirror = emitter.mirror.get(e, isFirstPerson) ? 2 : 1;
               float[] off = emitter.offset.get(isFirstPerson);
               float[] mot = emitter.motion.get(isFirstPerson);
               float[] randOff = emitter.randOffset.get(isFirstPerson);
               float[] randMot = emitter.randMotion.get(isFirstPerson);
               float yaw = entity.yBodyRot;
               BodyPart anchor = emitter.anchor;
               double f = anchor != null ? (double)(scale / 16.0F) : (double)scale;
               // Port: o Vec3 do 1.7.10 era mutável (o espelho troca o sinal de x a cada lado); aqui são os doubles
               double offX = (double)off[0] * f;
               double offY = (double)off[1] * f;
               double offZ = (double)off[2] * f;
               double motX = (double)mot[0];
               if (isFirstPerson) {
                  offY *= -1.0;
                  offZ *= -1.0;
                  if (emitter.lockFPYaw.get(e, isFirstPerson)) {
                     yaw = entity.getYRot();
                  }
               }

               for (int side = 0; side < mirror; side++) {
                  float scalem = 1.0F;
                  if (!emitter.isRGB) {
                     motX *= -1.0;
                     scalem = scale;
                  }

                  offX *= -1.0;
                  Vec3 offsets = new Vec3(offX, offY, offZ);
                  Vec3 motion = new Vec3(motX, (double)mot[1], (double)mot[2]);
                  Vec3 p = pos.add(isFirstPerson ? orient(offsets, (double)yaw) : orient(entity, biped, anchor, offsets, m, yaw, scale, isClientPlayer));
                  Vec3 m1 = emitter.isRGB ? motion : orient(motion, (double)yaw);

                  for (int i = 0; i < amount; i++) {
                     SHParticlesClient.scale(
                        emitter.constructor
                           .create(
                              entity.level(),
                              p.x + (Math.random() * 2.0 - 1.0) * (double)randOff[0] * (double)scale,
                              p.y + (Math.random() * 2.0 - 1.0) * (double)randOff[1] * (double)scale,
                              p.z + (Math.random() * 2.0 - 1.0) * (double)randOff[2] * (double)scale,
                              (m1.x + (Math.random() * 2.0 - 1.0) * (double)randMot[0]) * (double)scalem,
                              (m1.y + (Math.random() * 2.0 - 1.0) * (double)randMot[1]) * (double)scalem,
                              (m1.z + (Math.random() * 2.0 - 1.0) * (double)randMot[2]) * (double)scalem
                           ),
                        scale
                     );
                  }

                  if (anchor != null) {
                     anchor = anchor.opposite();
                  }
               }
            }
         }
      }

      public static Vec3 orient(Vec3 v, double yaw) {
         return v.yRot(-((float)Math.toRadians(yaw)));
      }

      /** O ponto, no referencial do corpo (já em blocos), girado pela pose da parte e pelo corpo, a partir da posição de partida. */
      public static Vec3 orient(LivingEntity entity, PartPose[] biped, BodyPart anchor, Vec3 v, Matrix m, float yaw, float scale, boolean isClientPlayer) {
         Vector3f p = new Vector3f((float)v.x, (float)v.y, (float)v.z);
         m.push();
         if (biped != null && anchor != null && biped[anchor.ordinal()] != null) {
            m = Mocap.capture(biped[anchor.ordinal()], m, scale / 16.0F);
         }

         m.transform(p);
         m.pop();
         v = new Vec3((double)p.x, (double)p.y, (double)p.z).yRot(-((float)Math.toRadians((double)yaw)));
         v = v.subtract(0.0, (double)(1.41F * Mocap.height(entity) / 1.8F), 0.0);
         if (!isClientPlayer && entity.isShiftKeyDown()) {
            v = v.subtract(0.0, (double)(2.0F * scale / 16.0F), 0.0);
         }

         return v;
      }
   }
}
