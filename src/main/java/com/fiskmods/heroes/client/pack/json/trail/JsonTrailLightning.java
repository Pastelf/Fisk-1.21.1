package com.fiskmods.heroes.client.pack.json.trail;

import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class JsonTrailLightning extends JsonConstantContainer implements ITrailAspect {
   private final JsonConstant<Integer> color = this.init("color", Integer.class, Integer.valueOf(-1));
   private final JsonConstant<Integer> density = this.init("density", Integer.class, Integer.valueOf(6));
   private final JsonConstant<Float> differ = this.init("differ", Float.class, Float.valueOf(0.435F));
   private final JsonConstant<Float> opacity = this.init("opacity", Float.class, Float.valueOf(1.0F));
   private Vec3 vecColor;

   @Override
   public Integer getColor() {
      return this.color.get();
   }

   @Override
   public Integer getColor(LivingEntity entity) {
      return this.getColor();
   }

   @Override
   public Vec3 getVecColor() {
      if (this.vecColor == null) {
         this.vecColor = SHRenderHelper.getColorFromHex(this.getColor());
      }

      return this.vecColor;
   }

   @Override
   public Vec3 getVecColor(LivingEntity entity) {
      return this.getVecColor();
   }

   @Override
   public boolean isLightning() {
      return true;
   }

   public Integer getDensity() {
      return this.density.get();
   }

   public Float getDiffer() {
      return this.differ.get();
   }

   public Float getOpacity() {
      return this.opacity.get();
   }
}
