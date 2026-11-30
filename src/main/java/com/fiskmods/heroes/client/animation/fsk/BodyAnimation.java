package com.fiskmods.heroes.client.animation.fsk;

import com.fiskmods.heroes.client.animation.GLProxy;
import com.fiskmods.heroes.common.DoubleIterator;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.phys.Vec3;

/**
 * Uma animação .fsk do corpo: as variáveis das partes mexem no modelo (apply(model, ...)) e as saídas "rotate",
 * "translate" e "pivot" giram o corpo inteiro (apply(motion, look, gl, ...)).
 */
public class BodyAnimation {
   private static final String[] VAR_NAMES = new String[]{
      "motX", "motY", "motZ", "lookX", "lookY", "lookZ", "limbSwing", "limbSwingAmount", "ticks", "bodyYaw", "yaw", "pitch"
   };
   private final IAnimation<HumanoidModel<?>> animation;
   private double[] pivotPoint = new double[3];
   private boolean isPivotSet;
   private float pivotScale;
   private boolean isFirstPerson;
   private boolean firstPerson;
   private GLProxy gl;

   public BodyAnimation(IAnimation<HumanoidModel<?>> anim) {
      this.animation = anim;
      anim.addListener(this::listen);
      anim.init(VAR_NAMES);
      anim.setup(null);
   }

   private void listen(String channel, double[] data) {
      if (this.gl != null) {
         if (channel.equals("firstPerson")) {
            this.firstPerson = data.length > 0 && data[0] == 1.0;
         } else if (this.isFirstPerson == this.firstPerson) {
            if (channel.equals("rotate")) {
               if (this.isPivotSet) {
                  this.gl.translate(
                     this.pivotPoint[0] * 0.6F * (double)this.pivotScale,
                     this.pivotPoint[1] * 1.8F * (double)this.pivotScale,
                     this.pivotPoint[2] * 0.6F * (double)this.pivotScale
                  );
               }

               DoubleIterator i = DoubleIterator.of(data);
               this.gl.rotate(i.next(), i.next(), i.next(), i.next());
               if (this.isPivotSet) {
                  this.gl.translate(
                     -this.pivotPoint[0] * 0.6F * (double)this.pivotScale,
                     -this.pivotPoint[1] * 1.8F * (double)this.pivotScale,
                     -this.pivotPoint[2] * 0.6F * (double)this.pivotScale
                  );
               }
            } else if (channel.equals("translate")) {
               DoubleIterator i = DoubleIterator.of(data);
               this.gl.translate(i.next() * (double)this.pivotScale, i.next() * (double)this.pivotScale, i.next() * (double)this.pivotScale);
            } else if (channel.equals("pivot")) {
               System.arraycopy(data, 0, this.pivotPoint, 0, Math.min(data.length, 3));
               this.isPivotSet = true;
            }
         }
      }
   }

   private void acceptData(
      Vec3 motion, Vec3 look, double limbSwing, double limbSwingAmount, double ticks, double renderYawOffset, double rotationYaw, double rotationPitch
   ) {
      this.animation.set(0, motion.x);
      this.animation.set(1, motion.y);
      this.animation.set(2, motion.z);
      this.animation.set(3, look.x);
      this.animation.set(4, look.y);
      this.animation.set(5, look.z);
      this.animation.set(6, limbSwing);
      this.animation.set(7, limbSwingAmount);
      this.animation.set(8, ticks);
      this.animation.set(9, renderYawOffset);
      this.animation.set(10, rotationYaw);
      this.animation.set(11, rotationPitch);
   }

   public void apply(
      HumanoidModel<?> model,
      float limbSwing,
      float limbSwingAmount,
      float ticks,
      float renderYawOffset,
      float rotationYaw,
      float rotationPitch,
      Vec3 motion,
      Vec3 look,
      float... data
   ) {
      this.gl = null;
      this.animation.prime(data);
      this.acceptData(motion, look, limbSwing, limbSwingAmount, ticks, renderYawOffset, rotationYaw, rotationPitch);
      this.animation.apply(model);
   }

   public void apply(
      Vec3 motion,
      Vec3 look,
      GLProxy glProxy,
      float scale,
      float limbSwing,
      float limbSwingAmount,
      float ticks,
      float renderYawOffset,
      float rotationYaw,
      float rotationPitch,
      float... data
   ) {
      this.pivotScale = scale;
      this.isPivotSet = false;
      this.firstPerson = false;
      this.gl = glProxy;
      this.animation.prime(data);
      this.acceptData(motion, look, limbSwing, limbSwingAmount, ticks, renderYawOffset, rotationYaw, rotationPitch);
      this.animation.acceptData().run();
   }

   /** Port: recebe o GLProxy do PoseStack do braço (no original era o GLProxy.RENDER global). */
   public void applyFirstPerson(Vec3 motion, Vec3 look, GLProxy gl, float ticks, float... data) {
      this.isFirstPerson = true;
      this.apply(motion, look, gl, 1.0F, 0.0F, 0.0F, ticks, 0.0F, 0.0F, 0.0F, data);
      this.isFirstPerson = false;
   }
}
