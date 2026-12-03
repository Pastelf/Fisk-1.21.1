package com.fiskmods.heroes.client.animation.fsk;

import com.fiskmods.fsk.Var;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.pack.json.model.AbstractTblModelRenderer;
import com.fiskmods.heroes.client.pack.json.model.TblModelBase;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;

/**
 * Liga as variáveis {parte_rotX}, {parte_posY}... de um .fsk às partes do modelo.
 * Port: o ModelRenderer do 1.7.10 servia aos dois tipos; na 1.21 o corpo usa ModelPart (rotateAngleX → xRot,
 * rotationPointX → x) e os modelos do Tabula usam a parte própria do port (AbstractTblModelRenderer, com os nomes
 * antigos). Por isso o tipo da parte (P) virou parâmetro, e cada tipo diz como ler e escrever os 6 valores.
 */
public abstract class ModelAnimationType<T, P> implements AnimationType<T> {
   private static final Pattern PATTERN = Pattern.compile("(.+)_(rot|pos)([X-Z])");

   public abstract Function<T, P> setup(T setup, String name);

   /** O valor j da parte: 0 a 2 são as rotações X, Y e Z; 3 a 5, o ponto de rotação. */
   protected abstract double get(P part, int j);

   protected abstract void set(P part, int j, double value);

   @Override
   public void setup(T setup, Var var, List<Consumer<T>> getters, List<Consumer<T>> setters) {
      Matcher m = PATTERN.matcher(var.name);
      if (m.matches()) {
         Function<T, P> func = this.setup(setup, m.group(1));
         if (func != null) {
            int i = m.group(2).equals("rot") ? 0 : 1;
            int j = i * 3 + m.group(3).charAt(0) - 'X'; // decompilador: era "i * 3 + 2 - 90 + c"
            setters.add(t -> {
               P part = func.apply(t);
               if (part != null) {
                  this.set(part, j, var.getAsDouble());
               }
            });
            getters.add(t -> {
               P part = func.apply(t);
               if (part != null) {
                  var.accept(this.get(part, j));
               }
            });
         }
      }
   }

   public static class BipedAnimationType extends ModelAnimationType<HumanoidModel<?>, ModelPart> {
      @Override
      public Function<HumanoidModel<?>, ModelPart> setup(HumanoidModel<?> setup, String s) {
         BodyPart part = BodyPart.get(s);
         return part != null ? part::getPart : null;
      }

      @Override
      protected double get(ModelPart r, int j) {
         return switch (j) {
            case 0 -> r.xRot;
            case 1 -> r.yRot;
            case 2 -> r.zRot;
            case 3 -> r.x;
            case 4 -> r.y;
            default -> r.z;
         };
      }

      @Override
      protected void set(ModelPart r, int j, double d) {
         switch (j) {
            case 0 -> r.xRot = (float)d;
            case 1 -> r.yRot = (float)d;
            case 2 -> r.zRot = (float)d;
            case 3 -> r.x = (float)d;
            case 4 -> r.y = (float)d;
            default -> r.z = (float)d;
         }
      }
   }

   /** As partes de um modelo do Tabula, pelo nome do cubo; a variável fica presa na parte do modelo do setup. */
   public static class TblAnimationType extends ModelAnimationType<TblModelBase, AbstractTblModelRenderer> {
      @Override
      public Function<TblModelBase, AbstractTblModelRenderer> setup(TblModelBase setup, String s) {
         AbstractTblModelRenderer r = setup.get(s);
         return r != null ? t -> r : null;
      }

      @Override
      protected double get(AbstractTblModelRenderer r, int j) {
         return switch (j) {
            case 0 -> r.rotateAngleX;
            case 1 -> r.rotateAngleY;
            case 2 -> r.rotateAngleZ;
            case 3 -> r.rotationPointX;
            case 4 -> r.rotationPointY;
            default -> r.rotationPointZ;
         };
      }

      @Override
      protected void set(AbstractTblModelRenderer r, int j, double d) {
         switch (j) {
            case 0 -> r.rotateAngleX = (float)d;
            case 1 -> r.rotateAngleY = (float)d;
            case 2 -> r.rotateAngleZ = (float)d;
            case 3 -> r.rotationPointX = (float)d;
            case 4 -> r.rotationPointY = (float)d;
            default -> r.rotationPointZ = (float)d;
         }
      }
   }
}
