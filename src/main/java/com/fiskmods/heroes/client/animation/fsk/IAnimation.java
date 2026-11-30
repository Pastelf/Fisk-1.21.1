package com.fiskmods.heroes.client.animation.fsk;

import java.util.function.BiConsumer;

public interface IAnimation<T> {
   void init(String[] varNames);

   void addListener(BiConsumer<String, double[]> listener);

   void setup(T setup);

   void set(int index, double value);

   IAnimation<T> prime(float... data);

   IAnimation<T> acceptData();

   void apply(T model);

   void run();

   static <T> IAnimation<T> empty() {
      return new IAnimation<T>() {
         @Override
         public void init(String[] varNames) {
         }

         @Override
         public void set(int index, double value) {
         }

         @Override
         public void addListener(BiConsumer<String, double[]> listener) {
         }

         @Override
         public void setup(T setup) {
         }

         @Override
         public IAnimation<T> prime(float... data) {
            return this;
         }

         @Override
         public IAnimation<T> acceptData() {
            return this;
         }

         @Override
         public void apply(T model) {
         }

         @Override
         public void run() {
         }
      };
   }
}
