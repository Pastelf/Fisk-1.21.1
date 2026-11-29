package com.fiskmods.heroes.pack.accessor;

import com.fiskmods.heroes.common.hero.power.ModifierEntry;

/**
 * STUB(port): wrapper mínimo; os métodos que os scripts usam (ver a tabela "API de JS" no PORTING) entram depois do
 * carregamento dos heróis. Por enquanto só guarda o objeto embrulhado.
 */
public class JSModifier {
   protected final ModifierEntry value;

   protected JSModifier(ModifierEntry value) {
      this.value = value;
   }

   public static JSModifier wrap(ModifierEntry value) {
      return value == null ? null : new JSModifier(value);
   }
}
