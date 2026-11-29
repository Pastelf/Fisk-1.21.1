package com.fiskmods.heroes.pack.accessor;

import net.minecraft.world.item.ItemStack;

/**
 * STUB(port): wrapper mínimo; os métodos que os scripts usam (ver a tabela "API de JS" no PORTING) entram depois do
 * carregamento dos heróis. Por enquanto só guarda o objeto embrulhado.
 */
public class JSItem {
   protected final ItemStack value;

   protected JSItem(ItemStack value) {
      this.value = value;
   }

   public static JSItem wrap(ItemStack value) {
      return value == null ? null : new JSItem(value);
   }
}
