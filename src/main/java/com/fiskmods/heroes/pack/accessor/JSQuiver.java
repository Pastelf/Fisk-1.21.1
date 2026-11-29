package com.fiskmods.heroes.pack.accessor;

import com.fiskmods.heroes.common.quiver.Quiver;

/**
 * STUB(port): wrapper mínimo; os métodos que os scripts usam (ver a tabela "API de JS" no PORTING) entram depois do
 * carregamento dos heróis. Por enquanto só guarda o objeto embrulhado.
 */
public class JSQuiver {
   protected final Quiver value;

   protected JSQuiver(Quiver value) {
      this.value = value;
   }

   public static JSQuiver wrap(Quiver value) {
      return value == null ? null : new JSQuiver(value);
   }
}
