package com.fiskmods.heroes.pack.accessor;

import com.fiskmods.heroes.common.config.Rule;

/**
 * STUB(port): wrapper mínimo; os métodos que os scripts usam (ver a tabela "API de JS" no PORTING) entram depois do
 * carregamento dos heróis. Por enquanto só guarda o objeto embrulhado.
 */
public class JSRule {
   protected final Rule<?> rule;
   protected final Object value;

   protected JSRule(Rule<?> rule, Object value) {
      this.rule = rule;
      this.value = value;
   }

   public static <T> JSRule wrap(Rule<T> rule, T value) {
      return new JSRule(rule, value);
   }
}
