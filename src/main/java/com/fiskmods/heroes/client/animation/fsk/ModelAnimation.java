package com.fiskmods.heroes.client.animation.fsk;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.pack.json.model.TblModelBase;
import com.fiskmods.heroes.util.SHClientUtils;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * Uma animação .fsk de um modelo do Tabula (o capacete do mk46, a garra do Dr. Octopus...): as variáveis
 * {cubo_rotX}, {cubo_posY}... mexem nas partes do modelo, com os mesmos dados de entrada das animações do corpo.
 * Port: o ClientRenderHandler.renderTick virou o proxy.getRenderTick; o limbSwing/limbSwingAmount é o walkAnimation.
 */
public class ModelAnimation {
   private static final String[] VAR_NAMES = new String[]{
      "motX", "motY", "motZ", "lookX", "lookY", "lookZ", "limbSwing", "limbSwingAmount", "ticks", "bodyYaw", "yaw", "pitch"
   };
   private final IAnimation<TblModelBase> animation;

   public ModelAnimation(IAnimation<TblModelBase> anim) {
      this.animation = anim;
      anim.init(VAR_NAMES);
   }

   public ModelAnimation setup(TblModelBase model) {
      this.animation.setup(model);
      return this;
   }

   public ModelAnimation prime(Entity entity, float... data) {
      // Port: o partial tick só é lido com uma entidade (sem ela, os dados de movimento ficam em zero, como no original).
      float partialTicks = entity != null ? FiskHeroes.proxy.getRenderTick() : 0.0F;
      this.animation.prime(data);
      if (entity != null) {
         Vec3 motion = SHClientUtils.getMotion(entity);
         this.animation.set(0, motion.x);
         this.animation.set(1, motion.y);
         this.animation.set(2, motion.z);
         this.animation.set(8, (double)((float)entity.tickCount + partialTicks));
         this.animation.set(10, (double)SHRenderHelper.interpolate(entity.getYRot(), entity.yRotO));
         this.animation.set(11, (double)SHRenderHelper.interpolate(entity.getXRot(), entity.xRotO));
      } else {
         this.animation.set(0, 0.0);
         this.animation.set(1, 0.0);
         this.animation.set(2, 0.0);
         this.animation.set(8, 0.0);
         this.animation.set(10, 0.0);
         this.animation.set(11, 0.0);
      }

      if (entity instanceof LivingEntity living) {
         Vec3 look = living.getViewVector(partialTicks);
         this.animation.set(3, look.x);
         this.animation.set(4, look.y);
         this.animation.set(5, look.z);
         this.animation.set(6, (double)living.walkAnimation.position(partialTicks));
         this.animation.set(7, (double)living.walkAnimation.speed(partialTicks));
         this.animation.set(9, (double)SHRenderHelper.interpolate(living.yBodyRot, living.yBodyRotO));
      } else {
         this.animation.set(3, 0.0);
         this.animation.set(4, 0.0);
         this.animation.set(5, 1.0);
         this.animation.set(6, 0.0);
         this.animation.set(7, 0.0);
         this.animation.set(9, 0.0);
      }

      return this;
   }

   public ModelAnimation apply(TblModelBase model) {
      this.animation.apply(model);
      return this;
   }
}
