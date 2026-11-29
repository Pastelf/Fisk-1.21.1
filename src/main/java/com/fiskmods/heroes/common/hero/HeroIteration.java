package com.fiskmods.heroes.common.hero;

/**
 * STUB(port): versão mínima para o sistema de DataVars compilar. A classe completa entra na camada 5.
 */
public class HeroIteration {
   public final Hero hero;
   public final String key;
   public final boolean disableMask;
   public final String soundProfile = null;

   public HeroIteration(Hero hero, String key) {
      this.hero = hero;
      this.key = key;
      this.disableMask = false;
   }

   public String getName() {
      return this.key;
   }

   public static HeroIteration get(String key) {
      return null;
   }
}
