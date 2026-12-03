package com.fiskmods.heroes.client.pack.js.mesh;

import com.fiskmods.heroes.client.pack.js.JSObject;
import com.fiskmods.heroes.client.pack.js.JSObjectReader;
import java.io.IOException;
import javax.script.ScriptException;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceProvider;

/** Uma malha em JS (models/mesh/*.js), ou um .mesh.json que empilha várias (JsonMesh). */
public class Mesh extends JSObject<Mesh, IMesh> {
   public static final String MODEL_DIR = "models/mesh/";
   public static final JSObjectReader<Mesh> READER = new JSObjectReader<>(Mesh::new, "mesh", MODEL_DIR);

   public Mesh(String raw) throws ScriptException {
      super(IMesh.class, raw);
   }

   public static float getWidth(MeshResolution res) {
      return res.widthSegs;
   }

   public static float getLength(MeshResolution res) {
      return res.lengthSegs;
   }

   public static IMesh read(ResourceProvider manager, ResourceLocation location) throws IOException {
      if (location.getPath().endsWith(".mesh.json")) {
         String s = location.toString();
         return JsonMesh.READER.read(manager, ResourceLocation.parse(s.substring(0, s.length() - 5))).get();
      } else {
         return READER.read(manager, location).object;
      }
   }
}
