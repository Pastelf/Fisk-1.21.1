package com.fiskmods.heroes.client.animation.fsk;

import com.fiskmods.fsk.Var;
import java.util.List;
import java.util.function.Consumer;

public interface AnimationType<T> {
   ModelAnimationType.BipedAnimationType BIPED = new ModelAnimationType.BipedAnimationType();
   ModelAnimationType.TblAnimationType TBL = new ModelAnimationType.TblAnimationType();
   // STUB(port): WING (asas, WingAnimation) entra com o efeito wings (Fase 5).

   void setup(T setup, Var var, List<Consumer<T>> getters, List<Consumer<T>> setters);
}
