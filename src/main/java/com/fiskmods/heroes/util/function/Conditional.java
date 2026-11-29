package com.fiskmods.heroes.util.function;

import com.google.common.util.concurrent.Runnables;
import java.util.Optional;
import java.util.function.Supplier;

public interface Conditional {
   void ifPresent(Runnable var1, Runnable var2);

   default void ifPresent(Runnable action) {
      this.ifPresent(action, Runnables.doNothing());
   }

   <T> Optional<T> get(Supplier<T> var1);
}
