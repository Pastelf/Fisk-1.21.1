package com.fiskmods.heroes.util.function;

@FunctionalInterface
public interface HandledSupplier<T, E extends Throwable> {
   T get() throws E;
}
