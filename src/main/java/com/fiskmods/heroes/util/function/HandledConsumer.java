package com.fiskmods.heroes.util.function;

@FunctionalInterface
public interface HandledConsumer<T, E extends Throwable> {
   void accept(T var1) throws E;
}
