package com.fiskmods.heroes.client.render;

import com.fiskmods.heroes.client.pack.json.trail.ITrailAspect;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Um raio ramificado: cada filho sai da ponta do pai, girado. */
public class Lightning {
   public List<Lightning> children = new ArrayList<>();
   public Lightning parent;
   public float scale;
   public float length;
   public float rotateAngleX;
   public float rotateAngleY;
   public float rotateAngleZ;
   public Vec3 lightningColor;

   public Lightning(float length, float scale) {
      this(length, scale, ITrailAspect.DEFAULT.getVecColor());
   }

   public Lightning(float length, float scale, Vec3 color) {
      this.scale = scale;
      this.length = length;
      this.lightningColor = color;
   }

   public void onUpdate(Level world) {
   }

   public Lightning addChild(Lightning child) {
      child.parent = this;
      child.scale = this.scale;
      child.lightningColor = this.lightningColor;
      this.children.add(child);
      return this;
   }

   public Lightning setRotation(float rotX, float rotY, float rotZ) {
      this.rotateAngleX = rotX;
      this.rotateAngleY = rotY;
      this.rotateAngleZ = rotZ;
      return this;
   }
}
