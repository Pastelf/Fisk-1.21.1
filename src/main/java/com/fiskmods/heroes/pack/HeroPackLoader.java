package com.fiskmods.heroes.pack;

import com.fiskmods.heroes.util.function.Conditional;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Carregador dos heropacks.
 * STUB(port): só o estado de reload e {@link #loaded()}; o reload em si entra na camada 6.
 */
public enum HeroPackLoader {
   INSTANCE;

   public static final Object FILE_LOCK = new Object();
   private static final Object RELOAD_LOCK = new Object();
   private boolean reloading;

   public static boolean isReloading() {
      return INSTANCE.reloading;
   }

   public static Conditional loaded() {
      return new Conditional() {
         @Override
         public void ifPresent(Runnable action, Runnable orElse) {
            synchronized (HeroPackLoader.RELOAD_LOCK) {
               (HeroPackLoader.INSTANCE.reloading ? orElse : action).run();
            }
         }

         @Override
         public <T> Optional<T> get(Supplier<T> value) {
            synchronized (HeroPackLoader.RELOAD_LOCK) {
               return HeroPackLoader.INSTANCE.reloading ? Optional.empty() : Optional.ofNullable(value.get());
            }
         }
      };
   }
}
