package com.fiskmods.heroes.util;

import java.text.DecimalFormat;
import java.util.IllegalFormatException;
import net.minecraft.locale.Language;
import net.minecraft.world.item.component.ItemAttributeModifiers;

/**
 * Formatação de textos traduzidos.
 * STUB(port): só o que os modifiers usam; o resto do SHFormatHelper original entra com as GUIs.
 */
public class SHFormatHelper {
   /** Port: era ItemStack.field_111284_a ("#.##"). */
   public static final DecimalFormat DECIMAL = ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT;

   /** Port: substitui o StatCollector.translateToLocalFormatted (funciona dos dois lados, ao contrário do I18n). */
   public static String translateFormatted(String key, Object... args) {
      String s = Language.getInstance().getOrDefault(key);
      try {
         return String.format(s, args);
      } catch (IllegalFormatException e) {
         return "Format error: " + s;
      }
   }
}
