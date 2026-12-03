package com.fiskmods.heroes.client.model.shape;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.List;

/**
 * Uma parte de modelo feita de formas livres (no lugar dos cubos do ModelRenderer), com filhos e rotação.
 * Port: as display lists do GL saíram; cada render() desenha as formas direto no VertexConsumer, com a PoseStack no
 * lugar da matriz do GL. A ordem das rotações (Z, Y, X) é a do original.
 * STUB(port): renderWithRotation e o ShapeFactory entram quando algum efeito precisar.
 */
public class ShapeRenderer {
   private static final float DEG = 180.0F / (float)Math.PI;
   public float textureWidth;
   public float textureHeight;
   public float rotationPointX;
   public float rotationPointY;
   public float rotationPointZ;
   public float rotateAngleX;
   public float rotateAngleY;
   public float rotateAngleZ;
   public boolean showModel = true;
   public boolean isHidden;
   public List<DrawnShape> shapeList = new ArrayList<>();
   public List<ShapeRenderer> childModels;
   private List<DrawnShape.Vertex> vertexList;
   private int vertexMode = 7;
   public float offsetX;
   public float offsetY;
   public float offsetZ;

   public ShapeRenderer(int width, int height) {
      this.setTextureSize(width, height);
   }

   public void addChild(ShapeRenderer renderer) {
      if (this.childModels == null) {
         this.childModels = new ArrayList<>();
      }

      this.childModels.add(renderer);
   }

   /**
    * Port: só os modos de quads: 7 (GL_QUADS) e 2903, que no original é GL_QUADS com o bit 2896 (GL_LIGHTING) marcando
    * "sem normal" (DrawnShape).
    */
   public void startBuilding(int mode) {
      this.vertexList = new ArrayList<>();
      this.vertexMode = mode;
   }

   public void startBuildingQuads() {
      this.startBuilding(7);
   }

   public void build() {
      this.addShape(this.vertexList.toArray(new DrawnShape.Vertex[0]));
      this.vertexList.clear();
   }

   public void addVertex(float x, float y, float z, float textureX, float textureY) {
      this.vertexList.add(new DrawnShape.Vertex(x, y, z, textureX, textureY));
   }

   public void addShape(DrawnShape.Vertex... vertices) {
      for (DrawnShape.Vertex vertex : vertices) {
         vertex.u = vertex.u / this.textureWidth;
         vertex.v = vertex.v / this.textureHeight;
      }

      this.shapeList.add(new DrawnShape((this.vertexMode & 2896) != 2896, vertices));
   }

   public void setRotationPoint(float x, float y, float z) {
      this.rotationPointX = x;
      this.rotationPointY = y;
      this.rotationPointZ = z;
   }

   public void render(PoseStack pose, VertexConsumer buffer, int light, int overlay, int color, float scale) {
      if (!this.isHidden && this.showModel) {
         pose.pushPose();
         pose.translate(this.offsetX, this.offsetY, this.offsetZ);
         this.postRender(pose, scale);
         PoseStack.Pose last = pose.last();
         for (DrawnShape shape : this.shapeList) {
            shape.draw(last, buffer, light, overlay, color, scale);
         }

         if (this.childModels != null) {
            for (ShapeRenderer child : this.childModels) {
               child.render(pose, buffer, light, overlay, color, scale);
            }
         }

         pose.popPose();
      }
   }

   public void postRender(PoseStack pose, float scale) {
      if (!this.isHidden && this.showModel) {
         if (this.rotationPointX != 0.0F || this.rotationPointY != 0.0F || this.rotationPointZ != 0.0F) {
            pose.translate(this.rotationPointX * scale, this.rotationPointY * scale, this.rotationPointZ * scale);
         }

         if (this.rotateAngleZ != 0.0F) {
            pose.mulPose(Axis.ZP.rotationDegrees(this.rotateAngleZ * DEG));
         }

         if (this.rotateAngleY != 0.0F) {
            pose.mulPose(Axis.YP.rotationDegrees(this.rotateAngleY * DEG));
         }

         if (this.rotateAngleX != 0.0F) {
            pose.mulPose(Axis.XP.rotationDegrees(this.rotateAngleX * DEG));
         }
      }
   }

   public ShapeRenderer setTextureSize(int width, int height) {
      this.textureWidth = width;
      this.textureHeight = height;
      return this;
   }
}
