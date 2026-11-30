package com.fiskmods.heroes.common;

import java.util.ArrayList;
import java.util.List;

public class PrioritizedExecutor {
   // Port: o Pair do original (common.Pair) virou um record local.
   private record Entry(float priority, Runnable runnable) {
   }

   private final List<Entry> list = new ArrayList<>();

   public void clear() {
      this.list.clear();
   }

   public void add(Float priority, Runnable r) {
      for (int i = 0; i < this.list.size(); i++) {
         if (priority < this.list.get(i).priority()) {
            this.list.add(i, new Entry(priority, r));
            return;
         }
      }

      this.list.add(new Entry(priority, r));
   }

   public void run() {
      this.list.forEach(t -> t.runnable().run());
   }
}
