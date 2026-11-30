package com.fiskmods.heroes.client.model.item;

import com.fiskmods.heroes.client.model.shape.ShapeRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.util.Mth;

/**
 * O escudo/lâmina que se abre a partir do braço (efeito "shield"): uma espinha de segmentos com dois lados que se
 * dobram. Port: o ModelBase saiu (só servia para o tamanho da textura) e o render recebe a PoseStack e o buffer.
 */
public class ModelRetractableShield {
   public final int segments;
   public final int center;
   public final int width;
   public int textureWidth = 32;
   public int textureHeight = 16;
   private final ShapeRenderer[] spine;
   private final ShapeRenderer[][][] sides;

   public ModelRetractableShield(int sideSegments, int spineLength, int spineCenter) {
      this.segments = sideSegments;
      this.center = spineCenter - 1;
      this.width = this.segments * 4 + 2;
      this.spine = new ShapeRenderer[spineLength];
      this.sides = new ShapeRenderer[spineLength][2][this.segments];

      while (this.textureWidth < this.width * 2) {
         this.textureWidth *= 2;
      }

      while (this.textureHeight < spineLength * 2) {
         this.textureHeight *= 2;
      }

      for (int i = 0; i < this.spine.length; i++) {
         int y = i < this.center ? -2 : 0;
         this.spine[i] = this.newShape(-1, y, 2, 2, this.segments * 2, i * 2);
         if (i > this.center) {
            this.spine[i - 1].addChild(this.spine[i]);
         } else if (i > 0) {
            this.spine[i].addChild(this.spine[i - 1]);
         }

         for (int side = 0; side < 2; side++) {
            ShapeRenderer prev = this.spine[i];
            int j = side * 2 - 1;

            for (int segment = 0; segment < this.segments; segment++) {
               ShapeRenderer shape = this.newShape(-side * 2, y, 2, 2, this.segments * 2 + j * (segment + 1) * 2, i * 2);
               prev.addChild(shape);
               prev = shape;
               this.sides[i][side][segment] = shape;
            }
         }
      }
   }

   private ShapeRenderer newShape(int x, int y, int w, int h, int u, int v) {
      ShapeRenderer shape = new ShapeRenderer(this.textureWidth, this.textureHeight);
      shape.startBuildingQuads();
      shape.addVertex(0.0F, y, x + w, u, v);
      shape.addVertex(0.0F, y + h, x + w, u, v + h);
      shape.addVertex(0.0F, y + h, x, u + w, v + h);
      shape.addVertex(0.0F, y, x, u + w, v);
      u += this.width;
      shape.addVertex(0.0F, y + h, x, u + w, v + h);
      shape.addVertex(0.0F, y + h, x + w, u, v + h);
      shape.addVertex(0.0F, y, x + w, u, v);
      shape.addVertex(0.0F, y, x, u + w, v);
      shape.build();
      return shape;
   }

   public void render(float mult, float curveX, float curveZ, float scale, PoseStack pose, VertexConsumer buffer, int light, int overlay, int color) {
      this.setAngles(mult, curveX / (this.spine.length - 2), curveZ / this.segments);
      this.spine[this.center].render(pose, buffer, light, overlay, color, scale);
   }

   public void setAngles(float mult, float curveX, float curveZ) {
      int max = Math.max(this.spine.length - this.center, this.center);

      for (int i = 0; i < this.spine.length; i++) {
         float f = Mth.clamp(i < this.center ? mult * max - this.center + i + 1.0F : mult * max - i + this.center, 0.0F, 1.0F);
         float f1 = 1.0F - f;
         if (i != this.center) {
            int j = i < this.center ? -1 : 1;
            this.spine[i].rotationPointY = 2 * j * f + (i == this.center - 1 ? 2 : 0);
            this.spine[i].rotateAngleX = 0.0F;
            if (i != this.center - 1) {
               this.spine[i].rotateAngleZ = -curveX * j * f;
            }
         }

         for (int side = 0; side < 2; side++) {
            int j = side * 2 - 1;

            for (int segment = 0; segment < this.segments; segment++) {
               ShapeRenderer shape = this.sides[i][side][segment];
               shape.rotationPointZ = (segment == 0 ? j : 0) - 2 * j * f;
               shape.rotationPointX = 0.1F * f1;
               shape.rotateAngleY = -curveZ * j * f;
            }
         }
      }
   }
}
