package com.fiskmods.heroes.common.hero.power;

public class PathJoiner {
   private final char delimiter;
   private final String path;

   private PathJoiner(char delimiter, String path) {
      this.delimiter = delimiter;
      this.path = path;
   }

   public PathJoiner(char delimiter) {
      this(delimiter, "");
   }

   public PathJoiner add(String s) {
      return new PathJoiner(this.delimiter, this.path.isEmpty() ? s : this.path + this.delimiter + s);
   }

   public PathJoiner restart(String s) {
      return new PathJoiner(this.delimiter, s);
   }

   @Override
   public String toString() {
      return this.path;
   }
}
