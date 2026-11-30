package com.fiskmods.heroes.client.pack.js.hero;

import com.fiskmods.heroes.client.pack.json.JsonHelper;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.mapper.Accessor;
import com.google.common.base.Preconditions;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.packs.resources.ResourceProvider;
import org.joml.Vector2f;
import org.joml.Vector3f;

/**
 * Uma constelação de feixes: de onde sai cada feixe de um poder (os dois olhos da visão de calor, as mãos...).
 * Port: o Point3f/Point2f do javax.vecmath viraram o Vector3f/Vector2f do JOML (os scripts só usam os campos x, y, z).
 */
@Accessor("JS Renderer Resources")
public class BeamConstlnHolder extends InitializableResource {
   final List<BeamConstlnHolder.Beam> beams = new ArrayList<>();

   public BeamConstlnHolder(String key) {
      // Port: o createResource passa a chave (sempre null nos scripts); a constelação não lê arquivo.
   }

   public BeamConstlnHolder() {
   }

   @Accessor.ParamNames({"obj"})
   @Accessor.ParamDescs({"Beam JSON object"})
   @Accessor.Desc("Loads and binds the specified JSON representation of a beam object to this constellation.\n\nCan only be invoked during the init() phase.")
   public BeamConstlnHolder.Beam bindBeam(Object obj) {
      this.assertInit("bindBeam");
      BeamConstlnHolder.Beam beam = new BeamConstlnHolder.Beam(Preconditions.checkNotNull(JsonHelper.fromJSSafe(obj)));
      this.beams.add(beam);
      return beam;
   }

   @Override
   protected void load(ResourceProvider manager) throws IOException {
      for (BeamConstlnHolder.Beam beam : this.beams) {
         beam.load();
      }
   }

   @Accessor("JS Renderer Resources")
   public static class Beam {
      private final String raw;
      @Accessor.Desc("Offset of this beam in pixels, relative to its anchor point.")
      public final Vector3f offset = new Vector3f();
      @Accessor.Desc("First-person offset of this beam in pixels, relative to its anchor point.")
      public Vector3f firstPerson;
      @Accessor.Desc("Width and height of this beam in pixels.")
      public final Vector2f size = new Vector2f(1.0F, 1.0F);
      @Accessor.Desc("The seed used to generate \"random\" beam renderer aspects, like lightning. Set to a random value if left blank.")
      public Long seed;
      BodyPart anchor;

      public Beam(String raw) {
         this.raw = raw;
      }

      public Beam(float x, float y, float z, float w, float h) {
         this.raw = null;
         this.offset.set(x, y, z);
         this.size.set(w, h);
      }

      public Beam() {
         this(0.0F, 0.0F, 0.0F, 1.0F, 1.0F);
      }

      public Beam(BeamConstlnHolder.Beam beam) {
         this.raw = null;
         this.offset.set(beam.offset);
         this.size.set(beam.size);
         this.seed = beam.seed;
         this.anchor = beam.anchor;
         if (beam.firstPerson != null) {
            this.firstPerson = new Vector3f(beam.firstPerson);
         }
      }

      Vector3f getOffset(boolean fp) {
         return fp && this.firstPerson != null ? this.firstPerson : this.offset;
      }

      private void load() throws IOException {
         if (this.raw != null) {
            // Artefato do decompilador: o try-with-resources tinha virado try/catch/finally à mão.
            try (JsonReader in = new JsonReader(new StringReader(this.raw))) {
               if (in.peek() == JsonToken.BEGIN_OBJECT) {
                  in.beginObject();

                  while (in.hasNext()) {
                     if (in.peek() == JsonToken.NAME) {
                        String name = in.nextName();
                        if (name.equals("anchor") && in.peek() == JsonToken.STRING) {
                           this.anchor = BodyPart.getOrDefault(in.nextString(), null);
                           continue;
                        }

                        if (name.equals("seed") && in.peek() == JsonToken.NUMBER) {
                           this.seed = (long)in.nextDouble();
                           continue;
                        }

                        if (in.peek() == JsonToken.BEGIN_ARRAY) {
                           if (name.equals("offset")) {
                              float[] a = JsonHelper.readArray3f(in);
                              this.offset.set(a[0], a[1], a[2]);
                              continue;
                           }

                           if (name.equals("firstPerson")) {
                              float[] a = JsonHelper.readArray3f(in);
                              this.firstPerson = new Vector3f(a[0], a[1], a[2]);
                              continue;
                           }

                           if (name.equals("size")) {
                              float[] a = JsonHelper.readArray2f(in);
                              this.size.set(a[0], a[1]);
                              continue;
                           }
                        }
                     }

                     in.skipValue();
                  }

                  in.endObject();
               }
            }
         }
      }
   }
}
