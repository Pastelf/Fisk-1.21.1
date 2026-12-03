package com.fiskmods.heroes.client;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.predicate.SHPredicates;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHClientUtils;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * A animação das asas quando o efeito wings não tem uma animação .fsk ligada: abertas para o planar.
 * Port: o ClientRenderHandler.renderTick virou o proxy.getRenderTick; o getSwingProgress é o getAttackAnim.
 */
public class DefaultWingAnimation {
   public static void apply(LivingEntity entity, WingPair pair, float timer) {
      float partialTicks = FiskHeroes.proxy.getRenderTick();
      Vec3 motion = SHClientUtils.getMotion(entity);
      float differential = SHRenderHelper.interpolate(entity.getYRot() - entity.yBodyRot, entity.yRotO - entity.yBodyRotO) / 180.0F;
      float boost = 1.0F;
      float dive = 1.0F;
      float descent = 0.0F;
      float drag = 0.0F;
      if (SHPredicates.GLIDING_FLIGHT2.test(entity)) {
         boost = Math.max(1.0F - timer, FiskMath.curve(Vars.GLIDING_TIMER.interpolate(entity, partialTicks)));
         drag = (float)Math.sqrt(motion.x * motion.x + motion.z * motion.z);
         drag = Mth.sqrt(FiskMath.curve(Math.min(drag / 2.0F, 1.0F)));
         int i = motion.y < 0.0 ? -1 : 1;
         descent = Math.min((float)i * (float)motion.y / 2.0F, 1.0F);
         descent = Mth.sqrt(FiskMath.curve(descent)) / 3.0F * (float)i;
      }

      if (motion.y < 0.0) {
         motion = motion.normalize();
         dive -= (float)Math.pow(-motion.y, 1.5) * boost;
      }

      pair.right.rotX = pair.left.rotX = FiskMath.lerp(0.2F + Math.abs(descent) * 0.8F, -0.2F, boost);
      pair.right.rotZ = pair.left.rotZ = 1.570796F * (1.0F - dive) - FiskMath.lerp(0.15F - descent * 0.9F, 0.4F, boost);
      float swing = entity.getAttackAnim(partialTicks);
      swing = Mth.sin(Mth.sqrt(swing) * (float)Math.PI * 2.0F) * 0.18F;
      pair.right.rotY = ((boost - 1.0F) * drag * 5.0F - 1.0F + differential * 2.0F * -1.0F) * 0.1F + swing;
      pair.left.rotY = ((boost - 1.0F) * drag * 5.0F - 1.0F + differential * 2.0F * 1.0F) * 0.1F - swing;
      pair.right.flexY = FiskMath.lerp(0.22222F + descent * 1.33333F + drag * 0.88888F, -0.333333F - differential * -1.0F * 0.88888F, boost);
      pair.left.flexY = FiskMath.lerp(0.22222F + descent * 1.33333F + drag * 0.88888F, -0.333333F - differential * 1.0F * 0.88888F, boost);
      pair.right.flexZ = pair.left.flexZ = FiskMath.lerp(Math.max(descent * 4.44444F, 0.0F) - 0.333333F, 0.444444F, boost);
   }

   public static void apply(Entity entity, WingPair pair, float timer) {
      if (entity instanceof LivingEntity living) {
         apply(living, pair, timer);
      }
   }
}
