package com.fiskmods.heroes.client.render;

import com.fiskmods.heroes.client.model.ModelHelper;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.common.Matrix;
import com.fiskmods.heroes.util.SHClientUtils;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * Calcula onde fica, no mundo, um ponto preso a uma parte do corpo (a mão, os olhos...), refazendo as rotações do
 * corpo numa {@link Matrix} sem desenhar nada.
 * Port: as partes vêm da pose guardada pelo ModelHelper.getModel (PartPose), no lugar do ModelBiped. As alturas do
 * 1.7.10 (entity.height) são as do jogador em pé (na 1.21 a caixa encolhe ao agachar; o original tratava o agachar à
 * parte, com os 2 pixels a menos).
 * STUB(port): o balanço na teia (rotateWebSwing), como no rotateCorpse; o getSize (caixa de
 * um modelo, para os itens).
 */
public class Mocap {
   public static Matrix capture(PartPose renderer, Matrix m, float scale) {
      if (renderer.xRot != 0.0F || renderer.yRot != 0.0F || renderer.zRot != 0.0F) {
         m.translate((double)(renderer.x * scale), (double)(renderer.y * scale), (double)(renderer.z * scale));
         if (renderer.zRot != 0.0F) {
            m.rotate((double)renderer.zRot * (180.0 / Math.PI), 0.0, 0.0, 1.0);
         }

         if (renderer.yRot != 0.0F) {
            m.rotate((double)renderer.yRot * (180.0 / Math.PI), 0.0, 1.0, 0.0);
         }

         if (renderer.xRot != 0.0F) {
            m.rotate((double)renderer.xRot * (180.0 / Math.PI), 1.0, 0.0, 0.0);
         }
      } else if (renderer.x != 0.0F || renderer.y != 0.0F || renderer.z != 0.0F) {
         m.translate((double)(renderer.x * scale), (double)(renderer.y * scale), (double)(renderer.z * scale));
      }

      return m;
   }

   public static void setup(LivingEntity entity, Matrix m, float scale, float partialTicks) {
      m.scale(-1.0, 1.0, -1.0);
      Vec3 motion = SHClientUtils.getMotion(entity);
      ModelHelper.rotateGliding(entity, motion, m, partialTicks);
      // STUB(port): ModelHelper.rotateWebSwing (balanço na teia), com as teias da Fase 6.
      ModelHelper.applyRotations(entity, motion, m, partialTicks, true);
      m.rotate(0.001F, 1.0, 0.0, 0.0);
      m.translate(0.0, (double)(1.62F * scale - 0.21F * height(entity) / 1.8F), 0.0);
      m.scale(-1.0, -1.0, 1.0);
   }

   public static Vec3 orient(LivingEntity entity, PartPose[] biped, BodyPart anchor, Vector3f p, Matrix m, float yawOffset, float scale, boolean isClientPlayer) {
      Vector3f point = new Vector3f(p.x * scale, p.y * scale, p.z * scale);
      m.push();
      if (biped != null && anchor != null && biped[anchor.ordinal()] != null) {
         m = capture(biped[anchor.ordinal()], m, scale);
      }

      m.transform(point);
      m.pop();
      Vec3 v = new Vec3((double)point.x, (double)point.y - (double)(1.41F * height(entity) / 1.8F), (double)point.z);
      if (!isClientPlayer && entity.isShiftKeyDown()) {
         v = v.subtract(0.0, (double)(2.0F * scale), 0.0);
      }

      if (yawOffset != 0.0F) {
         v = v.yRot(-((float)Math.toRadians((double)yawOffset)));
      }

      return v;
   }

   /** Port: o entity.height do 1.7.10, que não mudava ao agachar. */
   public static float height(LivingEntity entity) {
      return entity.getDimensions(Pose.STANDING).height();
   }
}
