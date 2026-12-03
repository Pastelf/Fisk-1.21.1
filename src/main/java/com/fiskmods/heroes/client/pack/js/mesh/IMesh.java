package com.fiskmods.heroes.client.pack.js.mesh;

import com.fiskmods.heroes.pack.accessor.entity.JSEntity;

/** Uma malha de capa: loadData recebe os dados do script do renderer e evaluate dá a posição de cada vértice. */
public interface IMesh {
   default void loadData(JSEntity entity, Object data, float width, float length, MeshResolution res) {
   }

   void evaluate(MeshVertex mesh, float x, float y, float width, float length);
}
