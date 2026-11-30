package com.fiskmods.heroes.client.animation.fsk;

import com.fiskmods.fsk.Var;
import java.util.List;
import java.util.function.Consumer;

public interface AnimationType<T> {
   ModelAnimationType.BipedAnimationType BIPED = new ModelAnimationType.BipedAnimationType();
   // STUB(port): TBL (modelos .tbl, ModelAnimation) e WING (asas, WingAnimation) entram com os modelos e as asas (Fase 5).

   void setup(T setup, Var var, List<Consumer<T>> getters, List<Consumer<T>> setters);
}
