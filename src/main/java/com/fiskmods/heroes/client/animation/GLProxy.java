package com.fiskmods.heroes.client.animation;

import com.mojang.blaze3d.vertex.PoseStack;
import org.joml.Quaternionf;

/**
 * Port: no original, RENDER e RENDER_MIRROR_X mexiam direto na matriz global do OpenGL (GL11). Na 1.21 não existe
 * matriz global no render de entidades, então eles viraram fábricas sobre um PoseStack ({@link #render(PoseStack)} e
 * {@link #renderMirrorX(PoseStack)}). Os ângulos continuam em graus, e o eixo é normalizado como no glRotate.
 */
public interface GLProxy {
   GLProxy NULL = new GLProxy() {
      @Override
      public void translate(double x, double y, double z) {
      }

      @Override
      public void rotate(double angle, double x, double y, double z) {
      }
   };

   static GLProxy render(PoseStack poseStack) {
      return new GLProxy() {
         @Override
         public void translate(double x, double y, double z) {
            poseStack.translate(x, y, z);
         }

         @Override
         public void rotate(double angle, double x, double y, double z) {
            GLProxy.rotate(poseStack, angle, x, y, z);
         }

         @Override
         public void scale(double x, double y, double z) {
            poseStack.scale((float)x, (float)y, (float)z);
         }
      };
   }

   static GLProxy renderMirrorX(PoseStack poseStack) {
      return new GLProxy() {
         @Override
         public void translate(double x, double y, double z) {
            poseStack.translate(-x, y, z);
         }

         @Override
         public void rotate(double angle, double x, double y, double z) {
            GLProxy.rotate(poseStack, angle, x, -y, -z);
         }

         @Override
         public void scale(double x, double y, double z) {
            poseStack.scale((float)x, (float)y, (float)z);
         }
      };
   }

   /** O glRotated: ângulo em graus em torno de um eixo qualquer (normalizado aqui; eixo nulo não gira nada). */
   private static void rotate(PoseStack poseStack, double angle, double x, double y, double z) {
      double len = Math.sqrt(x * x + y * y + z * z);
      if (len > 1.0E-8 && angle != 0.0) {
         poseStack.mulPose(new Quaternionf().rotationAxis((float)Math.toRadians(angle), (float)(x / len), (float)(y / len), (float)(z / len)));
      }
   }

   void translate(double x, double y, double z);

   void rotate(double angle, double x, double y, double z);

   default void scale(double x, double y, double z) {
   }

   default void scale(double factor) {
      this.scale(factor, factor, factor);
   }
}
