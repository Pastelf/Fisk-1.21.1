package com.fiskmods.heroes.client.animation.fsk;

import com.fiskmods.fsk.Var;
import com.fiskmods.heroes.client.WingPair;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Liga as variáveis {right_rotX}, {left_flexY}... de um .fsk de asas aos ângulos do WingPair (só escrita). */
public class WingAnimationType implements AnimationType<WingPair> {
   private static final Pattern PATTERN = Pattern.compile("(right|left)_(.+)");

   @Override
   public void setup(WingPair setup, Var var, List<Consumer<WingPair>> getters, List<Consumer<WingPair>> setters) {
      Matcher m = PATTERN.matcher(var.name);
      if (m.matches()) {
         BiConsumer<WingPair.Wing, Double> func = this.setup(m.group(2));
         if (func != null) {
            boolean flag = "right".equals(m.group(1));
            setters.add(t -> func.accept(flag ? t.right : t.left, var.getAsDouble()));
         }
      }
   }

   private BiConsumer<WingPair.Wing, Double> setup(String s) {
      return switch (s) {
         case "flexY" -> (w, d) -> w.flexY = d.floatValue();
         case "flexZ" -> (w, d) -> w.flexZ = d.floatValue();
         case "rotX" -> (w, d) -> w.rotX = d.floatValue();
         case "rotY" -> (w, d) -> w.rotY = d.floatValue();
         case "rotZ" -> (w, d) -> w.rotZ = d.floatValue();
         default -> null;
      };
   }
}
