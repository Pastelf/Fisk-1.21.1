package com.fiskmods.heroes.client.model;

import com.fiskmods.heroes.client.model.shape.ShapeRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.world.phys.Vec3;

/**
 * Uma esfera de quads (o campo de força). Port: era um ModelBase (textura 64x32); o Vec3 da 1.21 é imutável, e o
 * xRot/yRot dele giram como o rotateAroundX/rotateAroundY do 1.7.10.
 */
public class ModelSphere {
   private static final int TEXTURE_WIDTH = 64;
   private static final int TEXTURE_HEIGHT = 32;
   private final ShapeRenderer shape = new ShapeRenderer(TEXTURE_WIDTH, TEXTURE_HEIGHT);

   public ModelSphere(float radius, int equatorSegs, int domeSegs) {
      this.shape.startBuildingQuads();
      Vec3[][] verts = new Vec3[equatorSegs][domeSegs];

      for (int i = 0; i < equatorSegs; i++) {
         float f = (float)i / (float)equatorSegs;

         for (int j = 0; j < domeSegs; j++) {
            verts[i][j] = new Vec3(0.0, radius, 0.0)
               .xRot((float)Math.toRadians((float)j / (float)domeSegs * 180.0F))
               .yRot((float)Math.toRadians(f * 360.0F));
         }
      }

      Vec3 v0 = new Vec3(0.0, -radius, 0.0);

      for (int i = 0; i < equatorSegs; i++) {
         float f0 = (float)i / (float)equatorSegs;
         float f1 = (float)(i + 1) / (float)equatorSegs;

         for (int j = domeSegs - 2; j >= 0; j--) {
            float f10 = (float)j / (float)domeSegs;
            float f11 = (float)(j + 1) / (float)domeSegs;
            this.addVertex(verts[(i + 1) % equatorSegs][(j + 1) % domeSegs], f1, f11);
            this.addVertex(verts[(i + 1) % equatorSegs][j % domeSegs], f1, f10);
            this.addVertex(verts[i % equatorSegs][j % domeSegs], f0, f10);
            this.addVertex(verts[i % equatorSegs][(j + 1) % domeSegs], f0, f11);
         }

         float f10 = (float)(domeSegs - 1) / (float)domeSegs;
         Vec3 v00 = verts[i % equatorSegs][domeSegs - 1];
         Vec3 v01 = verts[(i + 1) % equatorSegs][domeSegs - 1];
         this.addVertex(v00, f0, f10);
         this.addVertex(v0, f0, 1.0F);
         this.addVertex(v0, f1, 1.0F);
         this.addVertex(v01, f1, f10);
      }

      this.shape.build();
   }

   private void addVertex(Vec3 v, float u, float v1) {
      this.shape.addVertex((float)v.x, (float)v.y, (float)v.z, TEXTURE_WIDTH * u, TEXTURE_HEIGHT * v1);
   }

   public int vertexCount() {
      return this.shape.shapeList.stream().mapToInt(s -> s.vertexPositions.length).sum();
   }

   public void render(PoseStack pose, VertexConsumer buffer, int light, int overlay, int color) {
      this.shape.render(pose, buffer, light, overlay, color, 1.0F);
   }
}
