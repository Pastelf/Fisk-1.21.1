package com.fiskmods.heroes.util.function;

@FunctionalInterface
public interface HandledPredicate<T, E extends Throwable> {
   boolean test(T var1) throws E;
}
