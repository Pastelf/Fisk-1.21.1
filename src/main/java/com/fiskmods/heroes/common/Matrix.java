package com.fiskmods.heroes.common;

import com.fiskmods.heroes.client.animation.GLProxy;
import java.util.Stack;
import org.joml.AxisAngle4d;
import org.joml.Matrix4d;
import org.joml.Matrix4f;
import org.joml.Quaterniond;
import org.joml.Quaternionf;
import org.joml.Vector3d;
import org.joml.Vector3f;

/**
 * Uma pilha de matrizes como a do OpenGL, para calcular posições (por exemplo, a de uma parte do corpo) sem desenhar.
 * Port: o Matrix4d/Point3f/Quat4f do javax.vecmath viraram os do JOML; a ordem das multiplicações é a mesma (cada
 * operação multiplica à direita, como o glTranslate/glRotate). O getRotation/getAngle usam o JOML.
 */
public class Matrix implements GLProxy {
   public Stack<Matrix4d> matrixStack = new Stack<>();

   public Matrix() {
      this.matrixStack.push(new Matrix4d());
   }

   public Matrix(Matrix m) {
      for (Matrix4d mat : m.matrixStack) {
         this.matrixStack.push(new Matrix4d(mat));
      }
   }

   public void push() {
      this.matrixStack.push(new Matrix4d(this.matrixStack.peek()));
   }

   public void pop() {
      if (this.matrixStack.size() < 2) {
         throw new java.util.EmptyStackException(); // Port: era o StackUnderflowError (do LWJGL antigo)
      } else {
         this.matrixStack.pop();
      }
   }

   @Override
   public void translate(double x, double y, double z) {
      this.matrixStack.peek().translate(x, y, z);
   }

   @Override
   public void rotate(double angle, double x, double y, double z) {
      double len = Math.sqrt(x * x + y * y + z * z);
      if (len > 0.0) {
         this.matrixStack.peek().rotate(Math.toRadians(angle), x / len, y / len, z / len);
      }
   }

   public void rotate(Quaternionf quat) {
      this.matrixStack.peek().rotate(new Quaterniond(quat));
   }

   public void rotate(Quaterniond quat) {
      this.matrixStack.peek().rotate(quat);
   }

   @Override
   public void scale(double x, double y, double z) {
      this.matrixStack.peek().scale(x, y, z);
   }

   /** Era o transform(Point3f): aplica a matriz inteira (com a translação) ao ponto. */
   public void transform(Vector3f point) {
      Vector3d v = this.matrixStack.peek().transformPosition(new Vector3d(point.x, point.y, point.z));
      point.set((float)v.x, (float)v.y, (float)v.z);
   }

   public Vector3f getTranslation() {
      Vector3f translation = new Vector3f();
      this.transform(translation);
      return translation;
   }

   public Quaternionf getRotation() {
      return this.matrixStack.peek().getNormalizedRotation(new Quaterniond()).get(new Quaternionf());
   }

   /**
    * Port: o quatérnio do vecmath (Matrix4d.get(Quat4f)) sai sempre com w ≥ 0, então o ângulo fica entre 0 e π; o do
    * JOML pode sair com w < 0 (ângulo até 2π, eixo invertido). Quem usa o ângulo × eixo (a capa) depende do original,
    * então o quatérnio é virado para w ≥ 0. Sem rotação definida (NaN), devolve tudo zero, como o original.
    */
   public AxisAngle4d getAngle() {
      Quaterniond q = this.matrixStack.peek().getNormalizedRotation(new Quaterniond());
      if (Double.isNaN(q.w)) {
         return new AxisAngle4d(0.0, 0.0, 0.0, 0.0);
      }

      if (q.w < 0.0) {
         q.set(-q.x, -q.y, -q.z, -q.w);
      }

      return new AxisAngle4d(q);
   }

   public Vector3f getScale() {
      Vector3d s = this.matrixStack.peek().getScale(new Vector3d());
      return new Vector3f((float)s.x, (float)s.y, (float)s.z);
   }

   public void multiply(Matrix matrix) {
      this.matrixStack.peek().mul(matrix.matrixStack.peek());
   }

   public void multiply(Matrix4d matrix) {
      this.matrixStack.peek().mul(matrix);
   }

   public void multiply(Matrix4f matrix) {
      this.matrixStack.peek().mul(new Matrix4d(matrix));
   }

   public void invert() {
      this.matrixStack.peek().invert();
   }

   @Override
   public String toString() {
      return (this.matrixStack.empty() ? new Vector3f() : this.getTranslation()).toString();
   }
}
