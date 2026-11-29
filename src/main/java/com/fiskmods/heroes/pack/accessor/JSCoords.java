package com.fiskmods.heroes.pack.accessor;

import com.fiskmods.heroes.common.DimensionalCoords;

/**
 * STUB(port): wrapper mínimo; os métodos que os scripts usam (ver a tabela "API de JS" no PORTING) entram depois do
 * carregamento dos heróis. Por enquanto só guarda o objeto embrulhado.
 */
public class JSCoords {
   protected final DimensionalCoords value;

   protected JSCoords(DimensionalCoords value) {
      this.value = value;
   }

   public static JSCoords wrap(DimensionalCoords value) {
      return value == null ? null : new JSCoords(value);
   }
}
