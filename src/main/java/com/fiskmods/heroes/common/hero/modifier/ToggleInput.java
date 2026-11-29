package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.proxy.CommonProxy;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class ToggleInput {
   private boolean prevState;
   private int toggleTimer;
   private final Supplier<Boolean> toggleState;

   public ToggleInput(Supplier<Boolean> s) {
      this.toggleState = s;
   }

   public ToggleInput(Predicate<CommonProxy.IMovementInput> p) {
      this(() -> p.test(FiskHeroes.proxy.getMovementInput()));
   }

   public void tick(boolean enable, Runnable r) {
      if (this.toggleTimer > 0) {
         this.toggleTimer--;
      }

      if (enable && !this.prevState && this.toggleState.get()) {
         if (this.toggleTimer > 0) {
            r.run();
         }

         if (this.toggleTimer == 0) {
            this.toggleTimer = 7;
         }
      }

      this.prevState = this.toggleState.get();
   }
}
