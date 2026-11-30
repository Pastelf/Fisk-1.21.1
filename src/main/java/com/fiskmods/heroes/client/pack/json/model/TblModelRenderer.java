package com.fiskmods.heroes.client.pack.json.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.EnumSet;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.core.Direction;

/** Uma parte do Tabula com um cubo (o addBox do ModelRenderer) e a escala própria do cubo. */
public class TblModelRenderer extends AbstractTblModelRenderer {
   public final float[] renderScale;

   public TblModelRenderer(TblModelBase model, TblCube c) {
      super(model, c.name);
      float grow = c.mcScale;
      this.cubes.add(new ModelPart.Cube(
         c.txOffset[0], c.txOffset[1], c.offset[0], c.offset[1], c.offset[2], c.dimensions[0], c.dimensions[1], c.dimensions[2], grow, grow, grow, c.txMirror,
         model.textureWidth, model.textureHeight, EnumSet.allOf(Direction.class)
      ));
      this.setRotationPoint(c.position[0], c.position[1], c.position[2]);
      this.rotateAngleX = (float)Math.toRadians(c.rotation[0]);
      this.rotateAngleY = (float)Math.toRadians(c.rotation[1]);
      this.rotateAngleZ = (float)Math.toRadians(c.rotation[2]);
      this.renderScale = c.scale[0] == 1.0F && c.scale[1] == 1.0F && c.scale[2] == 1.0F ? null : c.scale;
      this.setInitState();
   }

   /** A escala do cubo fica em volta do ponto de rotação, antes da rotação, como no original. */
   @Override
   public void render(PoseStack pose, VertexConsumer buffer, int light, int overlay, int color, float scale) {
      if (this.renderScale != null) {
         pose.pushPose();
         pose.translate(this.rotationPointX * scale, this.rotationPointY * scale, this.rotationPointZ * scale);
         pose.scale(this.renderScale[0], this.renderScale[1], this.renderScale[2]);
         pose.translate(-this.rotationPointX * scale, -this.rotationPointY * scale, -this.rotationPointZ * scale);
         super.render(pose, buffer, light, overlay, color, scale);
         pose.popPose();
      } else {
         super.render(pose, buffer, light, overlay, color, scale);
      }
   }
}
