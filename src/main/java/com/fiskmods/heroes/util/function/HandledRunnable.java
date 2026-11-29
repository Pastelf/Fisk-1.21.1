package com.fiskmods.heroes.util.function;

@FunctionalInterface
public interface HandledRunnable<E extends Exception> {
   void run() throws E;
}
