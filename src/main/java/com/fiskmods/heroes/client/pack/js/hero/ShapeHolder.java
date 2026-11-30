package com.fiskmods.heroes.client.pack.js.hero;

import com.fiskmods.heroes.client.pack.json.JsonHelper;
import com.fiskmods.heroes.client.pack.json.shape.JsonShape;
import com.fiskmods.heroes.mapper.Accessor;
import com.google.common.base.Preconditions;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceProvider;
import org.joml.Vector2f;
import org.joml.Vector3f;

/**
 * Uma forma do efeito "lines": a forma de models/shapes (opcional) e as linhas soltas do bindLine.
 * Port: o Point3f/Point2f do javax.vecmath viraram o Vector3f/Vector2f do JOML (os scripts só usam os campos x, y, z).
 */
@Accessor("JS Renderer Resources")
public class ShapeHolder extends ResourceHolder<JsonShape> {
   final List<ShapeHolder.Line> lines = new ArrayList<>();

   public ShapeHolder(String key) {
      super(key);
   }

   public ShapeHolder(ShapeHolder shape) {
      this(shape.key);
      this.value = shape.value;
      shape.lines.forEach(t -> this.lines.add(new ShapeHolder.Line(t)));
   }

   @Accessor.ParamNames({"obj"})
   @Accessor.ParamDescs({"Line JSON object"})
   @Accessor.Desc("Loads and binds the specified JSON representation of a line object to this shape.\n\nCan only be invoked during the init() phase.")
   public ShapeHolder.Line bindLine(Object obj) {
      this.assertInit("bindLine");
      ShapeHolder.Line line = new ShapeHolder.Line(Preconditions.checkNotNull(JsonHelper.fromJSSafe(obj)));
      this.lines.add(line);
      return line;
   }

   @Override
   protected void load(ResourceProvider manager) throws IOException {
      this.value = this.key == null ? null : JsonShape.READER.read(manager, ResourceLocation.parse(this.key));

      for (ShapeHolder.Line line : this.lines) {
         line.load();
      }
   }

   @Accessor("JS Renderer Resources")
   public static class Line {
      private final String raw;
      @Accessor.Desc("Offset of this line's start position in pixels, relative to its anchor point.")
      public final Vector3f start = new Vector3f();
      @Accessor.Desc("Offset of this line's end position in pixels, relative to its anchor point.")
      public final Vector3f end = new Vector3f();
      @Accessor.Desc("Width and height of this line in pixels.")
      public final Vector2f size = new Vector2f(1.0F, 1.0F);
      @Accessor.Desc("The seed used to generate \"random\" beam renderer aspects, like lightning. Set to a random value if left blank.")
      public Long seed;

      public Line(String raw) {
         this.raw = raw;
      }

      public Line(ShapeHolder.Line line) {
         this.raw = line.raw;
         this.start.set(line.start);
         this.end.set(line.end);
         this.size.set(line.size);
         this.seed = line.seed;
      }

      private void load() throws IOException {
         // Artefato do decompilador: o try-with-resources tinha virado try/catch/finally à mão.
         try (JsonReader in = new JsonReader(new StringReader(this.raw))) {
            if (in.peek() == JsonToken.BEGIN_OBJECT) {
               in.beginObject();

               while (in.hasNext()) {
                  if (in.peek() == JsonToken.NAME) {
                     String name = in.nextName();
                     if (name.equals("seed") && in.peek() == JsonToken.NUMBER) {
                        this.seed = (long)in.nextDouble();
                        continue;
                     }

                     if (in.peek() == JsonToken.BEGIN_ARRAY) {
                        if (name.equals("start")) {
                           float[] a = JsonHelper.readArray3f(in);
                           this.start.set(a[0], a[1], a[2]);
                           continue;
                        }

                        if (name.equals("end")) {
                           float[] a = JsonHelper.readArray3f(in);
                           this.end.set(a[0], a[1], a[2]);
                           continue;
                        }

                        if (name.equals("size")) {
                           float[] a = JsonHelper.readArray(in, new float[2], f -> f);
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
