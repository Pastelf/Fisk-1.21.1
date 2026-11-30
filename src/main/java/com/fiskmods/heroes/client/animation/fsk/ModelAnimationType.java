package com.fiskmods.heroes.client.animation.fsk;

import com.fiskmods.fsk.Var;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.ToDoubleFunction;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;

/**
 * Liga as variáveis {parte_rotX}, {parte_posY}... de um .fsk às partes do modelo.
 * Port: ModelRenderer virou ModelPart (rotateAngleX → xRot, rotationPointX → x).
 */
public abstract class ModelAnimationType<T> implements AnimationType<T> {
   private static final Pattern PATTERN = Pattern.compile("(.+)_(rot|pos)([X-Z])");
   private static final List<ToDoubleFunction<ModelPart>> GETTERS = List.of(r -> r.xRot, r -> r.yRot, r -> r.zRot, r -> r.x, r -> r.y, r -> r.z);
   private static final List<BiConsumer<ModelPart, Double>> SETTERS = List.of(
      (r, d) -> r.xRot = d.floatValue(),
      (r, d) -> r.yRot = d.floatValue(),
      (r, d) -> r.zRot = d.floatValue(),
      (r, d) -> r.x = d.floatValue(),
      (r, d) -> r.y = d.floatValue(),
      (r, d) -> r.z = d.floatValue()
   );

   public abstract Function<T, ModelPart> setup(T setup, String name);

   @Override
   public void setup(T setup, Var var, List<Consumer<T>> getters, List<Consumer<T>> setters) {
      Matcher m = PATTERN.matcher(var.name);
      if (m.matches()) {
         Function<T, ModelPart> func = this.setup(setup, m.group(1));
         if (func != null) {
            int i = m.group(2).equals("rot") ? 0 : 1;
            int j = i * 3 + m.group(3).charAt(0) - 'X'; // decompilador: era "i * 3 + 2 - 90 + c"
            setters.add(t -> {
               ModelPart part = func.apply(t);
               if (part != null) {
                  SETTERS.get(j).accept(part, var.getAsDouble());
               }
            });
            getters.add(t -> {
               ModelPart part = func.apply(t);
               if (part != null) {
                  var.accept(GETTERS.get(j).applyAsDouble(part));
               }
            });
         }
      }
   }

   public static class BipedAnimationType extends ModelAnimationType<HumanoidModel<?>> {
      @Override
      public Function<HumanoidModel<?>, ModelPart> setup(HumanoidModel<?> setup, String s) {
         BodyPart part = BodyPart.get(s);
         return part != null ? part::getPart : null;
      }
   }
}
