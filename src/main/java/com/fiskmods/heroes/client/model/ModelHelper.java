package com.fiskmods.heroes.client.model;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.animation.AnimationState;
import com.fiskmods.heroes.client.animation.GLProxy;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.player.DisplayEntity;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.predicate.SHPredicates;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHClientUtils;
import com.mojang.blaze3d.vertex.PoseStack;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/**
 * As animações dos trajes aplicadas no modelo do corpo.
 * STUB(port): só o que as animações .fsk dos trajes precisam: setRotationAngles (Mixin no fim do
 * HumanoidModel.setupAnim) e rotateCorpse (Mixin no fim do PlayerRenderer.setupRotations). O getModel guarda só a pose das partes. Ficam para depois: o
 * renderBipedPre, o escudo do Capitão América, o soco e o arco
 * reposicionados (DefaultAnimation), a esteira, o holograma, as animações dos itens (IAnimatedItem), o balanço na
 * teia (rotateWebSwing) e o "lights out".
 */
public class ModelHelper {
   /** Port: o PlayerRenderer.renderHand chama o setupAnim para o braço em 1ª pessoa; as animações do corpo não valem ali. */
   public static boolean renderingHand;

   public static void setRotationAngles(
      HumanoidModel<?> model, float limbSwing, float limbSwingAmount, float ticks, float rotationYaw, float rotationPitch, Entity entity
   ) {
      if (renderingHand) {
         return;
      }

      boolean tracking = HeroTracker.isTracking(entity);
      if (tracking) {
         // Port: o original zerava também body.y e punha os braços em y = 2; na 1.21 o vanilla já faz isso (e muda
         // esses valores ao agachar), então aqui só se volta ao padrão o que o vanilla não reinicia a cada quadro.
         model.head.x = 0.0F;
         model.head.z = 0.0F;
         model.body.x = 0.0F;
         model.body.z = 0.0F;
         model.rightLeg.x = -1.9F; // Port: era -2 (o 1.7.10 desenhava as pernas a ±2; o modelo da 1.21 usa ±1,9)
         model.leftLeg.x = 1.9F;
         model.head.zRot = 0.0F;
         model.body.zRot = 0.0F;
         model.rightLeg.zRot = 0.0F;
         model.leftLeg.zRot = 0.0F;

         if (DisplayEntity.isStatic(entity)) {
            for (ModelPart part : new ModelPart[]{model.head, model.hat, model.body, model.rightArm, model.leftArm, model.rightLeg, model.leftLeg}) {
               part.xRot = 0.0F;
               part.yRot = 0.0F;
               part.zRot = 0.0F;
            }

            return;
         }
      }

      if (entity instanceof LivingEntity living) {
         HeroIteration iter = HeroTracker.iter(living);
         if (iter != null) {
            float partialTicks = FiskHeroes.proxy.getRenderTick();
            ItemStack heldItem = living.getMainHandItem();
            float aiming = Vars.AIMING_TIMER.interpolate(living);
            float renderYawOffset = Mth.lerp(partialTicks, living.yBodyRotO, living.yBodyRot);
            Vec3 motion = SHClientUtils.getMotion(living);
            Vec3 look = living.getViewVector(partialTicks);
            AnimationState state = Vars.PLAYER_ANIMATION.get(living);
            HeroRenderer renderer = HeroRenderer.get(iter, living);
            renderer.applyAngles(
               living, motion, look, true, model, state, heldItem, aiming, limbSwing, limbSwingAmount, ticks, renderYawOffset, rotationYaw, rotationPitch
            );
            renderer.applyAngles(
               living, motion, look, false, model, state, heldItem, aiming, limbSwing, limbSwingAmount, ticks, renderYawOffset, rotationYaw, rotationPitch
            );
         }
      }

      model.hat.copyFrom(model.head);
      if (model instanceof PlayerModel<?> && entity instanceof LivingEntity) {
         PartPose[] poses = new PartPose[BodyPart.values().length];
         for (BodyPart part : BodyPart.values()) {
            ModelPart r = part.getPart(model);
            poses[part.ordinal()] = r != null ? r.storePose() : null;
         }

         MODEL.put(entity, poses);
      }
   }

   /**
    * Port: o original guardava o próprio ModelBiped de cada entidade (renderBipedPre) para os efeitos acharem as partes
    * do corpo depois (Mocap). Aqui fica uma cópia da pose (PartPose) das partes do modelo do jogador, tirada no fim do
    * setupAnim; os efeitos no mundo (feixes) desenham depois das entidades, no mesmo quadro.
    */
   private static final Map<Entity, PartPose[]> MODEL = new WeakHashMap<>();

   /** A pose das partes do corpo (pela ordem do BodyPart) no último quadro em que o modelo da entidade foi montado. */
   public static PartPose[] getModel(Entity entity) {
      return MODEL.get(entity);
   }

   /** Era o rotateCorpse(EntityPlayer, float): roda depois da rotação vanilla do corpo, no mesmo referencial. */
   public static void rotateCorpse(Player player, PoseStack poseStack, float partialTicks) {
      Vec3 motion = SHClientUtils.getMotion(player);
      rotateGliding(player, motion, GLProxy.render(poseStack), partialTicks);
      // STUB(port): rotateWebSwing (balanço na teia), com as teias da Fase 6.
      applyRotations(player, motion, GLProxy.render(poseStack), partialTicks, false);
   }

   /**
    * Planando, o corpo deita na direção do olhar e gira para o lado em que o herói está indo. Como no original, gira
    * em volta dos pés, no referencial do corpo (depois da rotação vanilla pelo yaw).
    */
   public static void rotateGliding(LivingEntity entity, Vec3 motion, GLProxy gl, float partialTicks) {
      float f = Vars.GLIDING_TIMER.interpolate(entity, partialTicks);
      boolean flag = SHPredicates.GLIDING_FLIGHT2.test(entity);
      if (f > 0.0F || flag) {
         f = FiskMath.curve(f);
         Vec3 look = entity.getViewVector(partialTicks);
         double vel = motion.x * motion.x + motion.z * motion.z;
         double dir = look.x * look.x + look.z * look.z;
         float f1 = 0.0F;
         float f2;
         if (flag && (f2 = Vars.WING_ANIMATION_TIMER.interpolate(entity, partialTicks)) > 0.0F) {
            f1 = Mth.sqrt(FiskMath.curve(Math.min((float)Math.sqrt(vel) / 4.0F, 1.0F))) * f2;
         }

         gl.rotate((double)((f - (1.0F - f) * f1 * 0.4F) * -(entity.getXRot() + 90.0F)), 1.0, 0.0, 0.0);
         if (f > 0.0F && vel > 0.0 && dir > 0.0) {
            double d = (motion.x * look.x + motion.z * look.z) / Math.sqrt(vel * dir);
            double d1 = motion.x * look.z - motion.z * look.x;
            gl.rotate(Math.signum(d1) * Math.acos(d) * 180.0 / Math.PI, 0.0, 1.0, 0.0);
         }
      }
   }

   /**
    * @param scaled se o GLProxy não é o do render do corpo (no original, gl != GLProxy.RENDER): aí as distâncias das
    *               animações seguem a escala do traje.
    */
   public static void applyRotations(LivingEntity entity, Vec3 motion, GLProxy gl, float partialTicks, boolean scaled) {
      HeroIteration iter = HeroTracker.iter(entity);
      if (iter != null) {
         float limbSwingAmount = entity.walkAnimation.speed(partialTicks);
         float limbSwing = entity.walkAnimation.position(partialTicks);
         float scale = scaled ? Vars.SCALE.interpolate(entity, partialTicks) : 1.0F;
         HeroRenderer.get(iter, entity)
            .applyRotations(
               entity,
               motion,
               entity.getViewVector(partialTicks),
               gl,
               Vars.PLAYER_ANIMATION.get(entity),
               scale,
               limbSwing,
               limbSwingAmount,
               (float)entity.tickCount + partialTicks,
               Mth.lerp(partialTicks, entity.yBodyRotO, entity.yBodyRot),
               Mth.lerp(partialTicks, entity.yRotO, entity.getYRot()),
               Mth.lerp(partialTicks, entity.xRotO, entity.getXRot())
            );
      }
   }
}
