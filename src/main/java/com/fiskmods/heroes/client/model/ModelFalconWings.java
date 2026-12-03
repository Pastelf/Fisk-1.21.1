package com.fiskmods.heroes.client.model;

import com.fiskmods.heroes.client.WingPair;
import com.fiskmods.heroes.client.model.shape.ShapeRenderer;
import com.fiskmods.heroes.util.FiskMath;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/**
 * As asas do Falcão (efeito wings): cada asa tem 8 segmentos encadeados, cada um com uma pena de cima e uma de baixo.
 * Port: o ModelBase virou uma classe simples (a textura 32x16 vai direto para as formas), e o render recebe a
 * PoseStack e o buffer no lugar da matriz do GL.
 */
public class ModelFalconWings {
   public static final int SEGS = 8;
   public final ShapeRenderer[] right;
   public final ShapeRenderer[] left;
   public final float yOffset;

   public ModelFalconWings(float offset) {
      this.right = new ShapeRenderer[16];
      this.left = new ShapeRenderer[16];
      this.yOffset = offset;

      for (int side = 0; side < 2; side++) {
         ShapeRenderer[] shapes = side == 0 ? this.right : this.left;
         int prog = side == 0 ? 26 : 0;
         int i = side * 2 - 1;

         for (int seg = 0; seg < 8; seg++) {
            ShapeRenderer top = new ShapeRenderer(32, 16);
            ShapeRenderer bottom = new ShapeRenderer(32, 16);
            int width = (seg != 0 && seg != 7 ? 3 : 4) * i;
            float y = seg == 0 ? this.yOffset - 2.0F : 0.0F;
            prog += width;
            top.startBuilding(2903);
            top.addVertex(0.0F, y + 4.0F, 0.0F, (float)(prog - width), (float)(8 * side + 4));
            top.addVertex((float)width, y + 4.0F, 0.0F, (float)prog, (float)(8 * side + 4));
            top.addVertex((float)width, y, 0.0F, (float)prog, (float)(8 * side));
            top.addVertex(0.0F, y, 0.0F, (float)(prog - width), (float)(8 * side));
            top.build();
            bottom.startBuilding(2903);
            bottom.addVertex(0.0F, 4.0F, 0.0F, (float)prog, (float)(8 * side + 8));
            bottom.addVertex((float)(-width), 4.0F, 0.0F, (float)(prog - width), (float)(8 * side + 8));
            bottom.addVertex((float)(-width), 0.0F, 0.0F, (float)(prog - width), (float)(8 * side + 4));
            bottom.addVertex(0.0F, 0.0F, 0.0F, (float)prog, (float)(8 * side + 4));
            bottom.build();
            top.addChild(bottom);
            shapes[seg] = top;
            shapes[seg + 8] = bottom;
            if (seg > 0) {
               shapes[seg - 1].addChild(top);
            }
         }
      }

      this.resetAngles();
   }

   /** Desenha uma asa (0 = direita, 1 = esquerda) com a escala s em volta da raiz. */
   public void render(int side, float s, float scale, PoseStack pose, VertexConsumer buffer, int light, int overlay, int color) {
      ShapeRenderer shape = (side == 0 ? this.right : this.left)[0];
      pose.pushPose();
      pose.translate(shape.offsetX, shape.offsetY, shape.offsetZ);
      pose.translate(shape.rotationPointX * scale, shape.rotationPointY * scale, shape.rotationPointZ * scale);
      pose.scale(s, s, s);
      pose.translate(-shape.offsetX, -shape.offsetY, -shape.offsetZ);
      pose.translate(-shape.rotationPointX * scale, -shape.rotationPointY * scale, -shape.rotationPointZ * scale);
      shape.render(pose, buffer, light, overlay, color, scale);
      pose.popPose();
   }

   public void resetAngles() {
      for (int side = 0; side < 2; side++) {
         ShapeRenderer[] shapes = side == 0 ? this.right : this.left;
         int i = side * 2 - 1;
         this.setRotateAngle(shapes[0], 0.0F, 0.0F, (float)(Math.PI / 2) * (float)i);
         this.setRotateAngle(shapes[1], 0.0F, 0.0F, (float)(Math.PI / 5) * (float)i);
         this.setRotateAngle(shapes[2], 0.0F, 0.0F, 1.0821041F * (float)i);
         this.setRotateAngle(shapes[3], 0.0F, 0.0F, 1.1693707F * (float)i);
         this.setRotateAngle(shapes[4], 0.0F, 0.0F, 1.012291F * (float)i);
         this.setRotateAngle(shapes[5], 0.0F, 0.0F, 1.1868238F * (float)i);
         this.setRotateAngle(shapes[6], 0.0F, 0.0F, 1.2740904F * (float)i);
         this.setRotateAngle(shapes[7], 0.0F, 0.0F, (float)(Math.PI * 2.0 / 5.0) * (float)i);

         for (int j = 0; j < 8; j++) {
            this.setRotateAngle(shapes[j + 8], 0.1F, 0.0F, 0.0F);
            shapes[j].rotateAngleX -= 0.01F;
            if (j > 0) {
               shapes[j].setRotationPoint((float)(3 * i), 0.0F, 0.0F);
               shapes[j + 8].setRotationPoint((float)(3 * i), 0.0F, 0.0F);
            }
         }

         shapes[0].setRotationPoint((this.yOffset + 2.0F) * (float)i, 2.0F, 1.8F);
         shapes[8].setRotationPoint((float)(4 * i), this.yOffset - 2.0F, 0.0F);
         shapes[1].setRotationPoint((float)(4 * i), this.yOffset - 2.0F, 0.0F);
         shapes[15].rotationPointX += (float)i;
      }
   }

   public void setAngles(Entity entity, WingPair pair, float wings, float shield) {
      this.resetAngles();
      if (entity instanceof Player) {
         float unfold = wings * wings;

         for (int side = 0; side < 2; side++) {
            ShapeRenderer[] shapes = side == 0 ? this.right : this.left;
            WingPair.Wing w = pair.get(side);
            int i = side * 2 - 1;
            float flexY = w.flexY / 8.0F * 1.8F * unfold * (float)i;
            float flexZ = w.flexZ / 8.0F * 1.8F;

            for (int seg = 0; seg < 8; seg++) {
               shapes[seg].rotateAngleX *= 1.0F - unfold;
               shapes[seg].rotateAngleZ *= 1.0F - unfold;
               shapes[seg + 8].rotationPointY += 4.0F * unfold;
               if (seg > 0) {
                  float prog = 1.0F - (float)seg / 8.0F;
                  if (flexZ < 0.0F) {
                     shapes[seg].rotationPointX = shapes[seg].rotationPointX + Mth.sin(flexZ * (float)Math.PI) * 3.5F * prog * unfold * (float)i;
                  }

                  prog = Mth.sin(prog * (float)Math.PI / 2.0F);
                  shapes[seg].rotateAngleY += flexY * prog;
                  shapes[seg].rotateAngleZ += flexZ * prog * unfold * (float)i;
                  shapes[seg].rotateAngleX += flexZ * prog * unfold * 0.04F;
               }
            }

            ShapeRenderer root = shapes[0];
            root.rotationPointX = root.rotationPointX + (this.yOffset + 1.5F) * wings * (float)i;
            root.rotationPointY -= 1.5F * (1.0F - wings);
            root.rotationPointZ += 1.5F * wings;
            root.rotateAngleX = w.rotX * wings;
            root.rotateAngleY = w.rotY * unfold * (float)i;
            root.rotateAngleZ = FiskMath.lerp((float)(Math.PI / 2), w.rotZ, wings) * (float)i;
         }
      }

      if (shield > 0.0F) {
         shield = FiskMath.curve(shield);
         float f = 1.0F - shield;

         for (int seg = 0; seg < 8; seg++) {
            this.right[seg].rotateAngleZ *= f;
            this.right[seg].rotateAngleX *= f;
            this.right[seg + 8].rotateAngleX *= f;
            this.right[seg + 8].rotationPointY = this.right[seg + 8].rotationPointY
               + ((float)(seg == 0 ? 2 : 4) - this.right[seg + 8].rotationPointY) * (1.0F - f);
         }

         ShapeRenderer root = this.right[0];
         root.rotationPointX -= 0.5F * shield;
         root.rotationPointY += 2.0F * shield;
         root.rotationPointZ += 1.0F * shield;
         root.rotateAngleZ += 0.3F * shield;
         root.rotateAngleX -= 0.1F * shield;
         root.rotateAngleY = root.rotateAngleY + 0.1F * shield + 0.8F * Mth.sin((float)((double)shield * Math.PI));
         this.right[1].rotateAngleY -= 1.2F * shield;
         this.right[2].rotateAngleY -= 1.1F * shield;
         this.right[3].rotateAngleY -= 0.4F * shield;
         this.right[4].rotateAngleY -= 0.3F * shield;
         this.right[5].rotateAngleY -= 0.1F * shield;
         this.right[6].rotateAngleY -= 0.1F * shield;
         this.right[7].rotateAngleY -= 0.1F * shield;
      }
   }

   public void setRotateAngle(ShapeRenderer renderer, float x, float y, float z) {
      renderer.rotateAngleX = x;
      renderer.rotateAngleY = y;
      renderer.rotateAngleZ = z;
   }
}
