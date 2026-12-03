package com.fiskmods.heroes.client;

/** Os ângulos das duas asas (efeito wings), que as animações de asa preenchem e o ModelFalconWings aplica. */
public class WingPair {
   public final WingPair.Wing right = new WingPair.Wing();
   public final WingPair.Wing left = new WingPair.Wing();

   public WingPair.Wing get(int index) {
      return index == 0 ? this.right : this.left;
   }

   public static class Wing {
      public float flexY;
      public float flexZ;
      public float rotX;
      public float rotY;
      public float rotZ;
   }
}
