package com.fiskmods.heroes.client.pack.json.hero;

import com.fiskmods.heroes.client.SHResourceHandler;
import com.fiskmods.heroes.client.texture.StitchedTexture;
import com.fiskmods.heroes.client.texture.TextureOperation;
import com.fiskmods.heroes.common.Pair;
import com.google.common.collect.ImmutableList;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceProvider;

/** Uma textura composta gerada: a textura "in" com as operações de "transform", guardada em "out". */
public class TexturePathModifier extends TexturePath {
   public final TexturePath pathIn;
   public final ImmutableList<Pair<TextureOperation, Object>> transforms;

   public TexturePathModifier(ResourceVarTx tx, String in, String out, List<Pair<TextureOperation, Object>> transforms) {
      super(tx, out);
      this.pathIn = TexturePath.of(tx, in);
      this.transforms = transforms != null ? ImmutableList.copyOf(transforms) : null;
   }

   public TexturePathModifier(ResourceVarTx tx, String in) {
      this(tx, in, null, null);
   }

   /** Port: o manager.loadTexture virou o registro no TextureManager pelo SHResourceHandler (na thread de render). */
   @Override
   public void load(ResourceProvider manager, ResourceVarTx tx, Map<String, String> perm) {
      Object[] args = perm.values().toArray();
      ResourceLocation out = ResourceLocation.parse(this.formatPath(args));
      if (this.pathIn != null && this.transforms != null) {
         ResourceLocation in = ResourceLocation.parse(this.pathIn.formatPath(args));
         SHResourceHandler.registerTexture(out, new StitchedTexture(in, tx, this.transforms, args));
         tx.load(in);
      }

      tx.load(out);
   }

   /** A textura gerada com estes valores, montada sem a placa de vídeo (para os testes). */
   public StitchedTexture createTexture(ResourceVarTx tx, Object... args) {
      return new StitchedTexture(ResourceLocation.parse(this.pathIn.formatPath(args)), tx, this.transforms, args);
   }

   public static Function<ResourceVarTx, TexturePath> read(JsonReader in, String textureDir) throws IOException {
      String name = "";
      in.beginObject();
      List<Pair<TextureOperation, Object>> transforms = null;
      String textureIn = null;
      String textureOut = null;

      while (in.hasNext()) {
         JsonToken next = in.peek();
         if (next == JsonToken.NAME) {
            name = in.nextName();
         } else if (name.equals("in") && next == JsonToken.STRING) {
            textureIn = in.nextString();
         } else if (name.equals("out") && next == JsonToken.STRING) {
            textureOut = in.nextString();
         } else if (name.equals("transform") && next == JsonToken.BEGIN_ARRAY) {
            transforms = new LinkedList<>();
            in.beginArray();

            while (in.hasNext()) {
               if (in.peek() == JsonToken.BEGIN_OBJECT) {
                  TextureOperation operation = null;
                  Object suppliedValue = null;
                  in.beginObject();

                  while (in.hasNext()) {
                     next = in.peek();
                     if (next == JsonToken.NAME) {
                        name = in.nextName();
                     } else if (name.equals("operation") && next == JsonToken.STRING) {
                        try {
                           operation = TextureOperation.valueOf(in.nextString());
                        } catch (IllegalArgumentException e) {
                        }
                     } else if (name.equals("supply") && next == JsonToken.STRING) {
                        suppliedValue = in.nextString();
                     } else if (name.equals("supply") && next == JsonToken.NUMBER) {
                        suppliedValue = in.nextDouble();
                     } else {
                        in.skipValue();
                     }
                  }

                  if (operation != null && suppliedValue != null) {
                     transforms.add(Pair.of(operation, suppliedValue));
                  }

                  in.endObject();
               } else {
                  in.skipValue();
               }
            }

            in.endArray();
         } else {
            in.skipValue();
         }
      }

      in.endObject();
      if (textureIn != null && !textureIn.isEmpty() && textureOut != null && !textureOut.isEmpty() && transforms != null && !transforms.isEmpty()) {
         List<Pair<TextureOperation, Object>> list = transforms;
         String texIn = textureIn;
         String texOut = textureOut;
         return tx -> new TexturePathModifier(tx, texIn, texOut, list);
      } else {
         return null;
      }
   }
}
