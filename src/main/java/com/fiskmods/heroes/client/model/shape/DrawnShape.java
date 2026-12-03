package com.fiskmods.heroes.client.model.shape;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Vector3f;

/**
 * Uma forma de um ShapeRenderer: vértices com posição e textura.
 * Port: o PositionTextureVertex do 1.7.10 virou o Vertex daqui, e o Tessellator virou o VertexConsumer. Só
 * quadriláteros (o GL_QUADS do original; o RenderType dos efeitos é de QUADS). A normal é a do original (do 1º, 2º
 * e 3º vértices), igual para a forma inteira.
 * STUB(port): os outros modos de GL (triângulos, linhas) e as formas só com vetores (sem textura), usados pelo
 * ShapeFactory, entram quando algum efeito precisar.
 */
public class DrawnShape {
   public final Vertex[] vertexPositions;
   private final Vector3f normal = new Vector3f(0.0F, 1.0F, 0.0F);

   public DrawnShape(Vertex... vertices) {
      this(true, vertices);
   }

   /**
    * Sem normal (o modo com o bit 2896 do original, usado pelas asas do ModelFalconWings), o Tessellator não mandava
    * normal e valia a do estado do GL. Port: a normal fica fixa para cima (-Y no espaço do modelo), então a forma tem
    * a mesma luz dos dois lados.
    */
   public DrawnShape(boolean normals, Vertex... vertices) {
      this.vertexPositions = vertices;
      if (!normals) {
         this.normal.set(0.0F, -1.0F, 0.0F);
      } else if (vertices.length > 2) {
         // no 1.7.10, a.subtract(b) era b - a
         Vector3f a = new Vector3f(vertices[0].x - vertices[1].x, vertices[0].y - vertices[1].y, vertices[0].z - vertices[1].z);
         Vector3f b = new Vector3f(vertices[2].x - vertices[1].x, vertices[2].y - vertices[1].y, vertices[2].z - vertices[1].z);
         b.cross(a, this.normal);
         if (this.normal.lengthSquared() > 0.0F) {
            this.normal.normalize();
         }
      }
   }

   public void draw(PoseStack.Pose pose, VertexConsumer buffer, int light, int overlay, int color, float scale) {
      for (Vertex v : this.vertexPositions) {
         buffer.addVertex(pose, v.x * scale, v.y * scale, v.z * scale)
            .setColor(color)
            .setUv(v.u, v.v)
            .setOverlay(overlay)
            .setLight(light)
            .setNormal(pose, this.normal.x, this.normal.y, this.normal.z);
      }
   }

   public static class Vertex {
      public final float x;
      public final float y;
      public final float z;
      public float u;
      public float v;

      public Vertex(float x, float y, float z, float u, float v) {
         this.x = x;
         this.y = y;
         this.z = z;
         this.u = u;
         this.v = v;
      }
   }
}
