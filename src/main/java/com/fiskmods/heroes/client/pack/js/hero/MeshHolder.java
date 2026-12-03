package com.fiskmods.heroes.client.pack.js.hero;

import com.fiskmods.heroes.client.pack.js.mesh.IMesh;
import com.fiskmods.heroes.client.pack.js.mesh.Mesh;
import com.fiskmods.heroes.client.pack.js.mesh.MeshResolution;
import com.fiskmods.heroes.client.pack.js.mesh.MeshVertex;
import com.fiskmods.heroes.mapper.Accessor;
import com.fiskmods.heroes.pack.accessor.entity.JSEntity;
import java.io.IOException;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceProvider;

/** A malha de uma capa (models/mesh), com os dados que o script do renderer passa a cada desenho (setData). */
@Accessor("JS Renderer Resources")
public class MeshHolder extends ResourceHolder<IMesh> {
   private Object data;

   public MeshHolder(String key) {
      super(key);
   }

   public void setData(Object obj) {
      this.data = obj;
   }

   @Accessor.Hide
   public boolean isLoaded() {
      return this.value != null;
   }

   void loadData(JSEntity entity, float width, float length, MeshResolution res) {
      this.value.loadData(entity, this.data, width, length, res);
   }

   MeshVertex apply(MeshVertex mesh, float x, float y, float width, float length) {
      this.value.evaluate(mesh, x, y, width, length);
      return mesh;
   }

   @Override
   protected void load(ResourceProvider manager) throws IOException {
      this.value = Mesh.read(manager, ResourceLocation.parse(this.key));
   }
}
