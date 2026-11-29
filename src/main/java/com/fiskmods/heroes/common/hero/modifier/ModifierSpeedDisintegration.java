package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.util.SHFormatHelper;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import java.util.WeakHashMap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public class ModifierSpeedDisintegration extends Modifier {
   private final WeakHashMap<Entity, Float> distanceWalked = new WeakHashMap<>();
   private final WeakHashMap<Entity, Vec3> prevPos = new WeakHashMap<>();

   public ModifierSpeedDisintegration() {
      this.setFormatting("power.property.disintegration", PowerProperty.FACTOR, SHFormatHelper.DECIMAL::format);
   }

   // STUB(port): comportamento ainda não portado: onUpdate
}
