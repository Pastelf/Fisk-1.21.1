package com.fiskmods.heroes.util.function;

@FunctionalInterface
public interface BiCallable<T, U> {
   void call(T var1, U var2) throws Exception;
}
