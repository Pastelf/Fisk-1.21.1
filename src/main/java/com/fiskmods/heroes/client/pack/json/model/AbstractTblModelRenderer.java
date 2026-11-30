package com.fiskmods.heroes.client.pack.json.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.model.geom.ModelPart;

/**
 * Uma parte de um modelo do Tabula, com filhos e a pose padrão (as animações mudam a pose, e cada render volta ao
 * padrão).
 * Port: era um ModelRenderer do 1.7.10. Na 1.21 o ModelPart é montado de uma vez (bake), e aqui as partes nascem do
 * .tbl na hora; então esta classe guarda os cubos (ModelPart.Cube, que já desenha um cubo com o layout de UV do
 * ModelBox) e faz o render do ModelRenderer com a PoseStack: ponto de rotação, rotações em Z, Y e X, cubos e filhos.
 * O offsetX/Y/Z do ModelRenderer saiu (o .tbl não usa).
 */
public abstract class AbstractTblModelRenderer {
   public final String boxName;
   public AbstractTblModelRenderer parent;
   public float rotationPointX;
   public float rotationPointY;
   public float rotationPointZ;
   public float rotateAngleX;
   public float rotateAngleY;
   public float rotateAngleZ;
   public boolean showModel = true;
   public boolean isHidden;
   public List<AbstractTblModelRenderer> childModels;
   protected final List<ModelPart.Cube> cubes = new ArrayList<>();
   private float defRotationPointX;
   private float defRotationPointY;
   private float defRotationPointZ;
   private float defRotateAngleX;
   private float defRotateAngleY;
   private float defRotateAngleZ;

   public AbstractTblModelRenderer(TblModelBase model, String name) {
      this.boxName = name;
      model.add(this);
   }

   public void addChild(AbstractTblModelRenderer renderer) {
      if (this.childModels == null) {
         this.childModels = new ArrayList<>();
      }

      this.childModels.add(renderer);
      renderer.parent = this;
   }

   public void setRotationPoint(float x, float y, float z) {
      this.rotationPointX = x;
      this.rotationPointY = y;
      this.rotationPointZ = z;
   }

   protected void setInitState() {
      this.defRotationPointX = this.rotationPointX;
      this.defRotationPointY = this.rotationPointY;
      this.defRotationPointZ = this.rotationPointZ;
      this.defRotateAngleX = this.rotateAngleX;
      this.defRotateAngleY = this.rotateAngleY;
      this.defRotateAngleZ = this.rotateAngleZ;
   }

   public void render(PoseStack pose, VertexConsumer buffer, int light, int overlay, int color, float scale) {
      this.renderPart(pose, buffer, light, overlay, color, scale);
      this.resetOwnDefaults();
   }

   /** O ModelRenderer.render do 1.7.10. */
   protected void renderPart(PoseStack pose, VertexConsumer buffer, int light, int overlay, int color, float scale) {
      if (!this.isHidden && this.showModel) {
         pose.pushPose();
         this.postRender(pose, scale);
         PoseStack.Pose last = pose.last();
         for (ModelPart.Cube cube : this.cubes) {
            cube.compile(last, buffer, light, overlay, color);
         }

         if (this.childModels != null) {
            for (AbstractTblModelRenderer child : this.childModels) {
               child.render(pose, buffer, light, overlay, color, scale);
            }
         }

         pose.popPose();
      }
   }

   /** Leva a matriz até esta parte (o ModelRenderer.postRender do 1.7.10). */
   public void postRender(PoseStack pose, float scale) {
      pose.translate(this.rotationPointX * scale, this.rotationPointY * scale, this.rotationPointZ * scale);
      if (this.rotateAngleZ != 0.0F) {
         pose.mulPose(Axis.ZP.rotation(this.rotateAngleZ));
      }

      if (this.rotateAngleY != 0.0F) {
         pose.mulPose(Axis.YP.rotation(this.rotateAngleY));
      }

      if (this.rotateAngleX != 0.0F) {
         pose.mulPose(Axis.XP.rotation(this.rotateAngleX));
      }
   }

   private void resetOwnDefaults() {
      this.rotationPointX = this.defRotationPointX;
      this.rotationPointY = this.defRotationPointY;
      this.rotationPointZ = this.defRotationPointZ;
      this.rotateAngleX = this.defRotateAngleX;
      this.rotateAngleY = this.defRotateAngleY;
      this.rotateAngleZ = this.defRotateAngleZ;
   }

   public void resetDefaults() {
      this.resetOwnDefaults();
      if (this.childModels != null) {
         this.childModels.forEach(AbstractTblModelRenderer::resetDefaults);
      }
   }
}
