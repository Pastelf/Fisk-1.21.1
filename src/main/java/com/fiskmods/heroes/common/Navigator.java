package com.fiskmods.heroes.common;

import java.util.Stack;
import java.util.StringJoiner;

public class Navigator {
   private final Stack<String> stack = new Stack<>();

   public void reset() {
      this.stack.clear();
   }

   public boolean isEmpty() {
      return this.stack.isEmpty();
   }

   public void push(String path) {
      this.stack.push(path);
   }

   public void back() {
      if (!this.isEmpty()) {
         this.stack.pop();
      }
   }

   public String path() {
      StringJoiner s = new StringJoiner(" > ");
      this.stack.forEach(s::add);
      return s.toString();
   }
}
