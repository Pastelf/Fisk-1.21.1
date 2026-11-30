package com.fiskmods.heroes.client.pack.json.model;

import com.google.common.base.Preconditions;
import com.google.gson.Gson;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceProvider;

/**
 * Lê os modelos do Tabula de models/tabula/ (um .tbl é um zip com o model.json).
 * STUB(port): o formato 5 (Tbl5Model, só o afro do Deadpool Bob Ross no mod) devolve null por enquanto, e o efeito
 * que o usa não desenha.
 */
public class JsonModel {
   public static final String MODEL_DIR = "models/tabula/";
   private static final Map<ResourceLocation, Optional<ITblModel>> CACHE = new HashMap<>();
   private static final Pattern VERSION = Pattern.compile("\"projVersion\": *(\\d)");

   public static void clearCache() {
      CACHE.clear();
   }

   public static ITblModel read(ResourceProvider manager, ResourceLocation location) throws IOException {
      Optional<ITblModel> cached = CACHE.get(location);
      if (cached != null) {
         return cached.orElse(null);
      }

      ITblModel model;
      try {
         Resource resource = manager.getResourceOrThrow(location.withPath(MODEL_DIR + location.getPath() + ".tbl"));
         String s;
         try (InputStream in = getModelJsonStream(location, resource.open());
            BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            s = reader.lines().collect(Collectors.joining("\n"));
         }

         Matcher m = VERSION.matcher(s);
         if (!m.find()) {
            throw new IllegalArgumentException("Unable to locate file version format");
         }

         int i = Integer.parseInt(m.group(1));
         if (i > 4) {
            model = null; // STUB(port): Tbl5Model
         } else if (i >= 2) {
            model = Preconditions.checkNotNull(new Gson().fromJson(s, TblModel.class));
         } else {
            throw new IllegalArgumentException("Unrecognized file version format: " + i);
         }
      } catch (Exception e) {
         throw new IOException(String.format("Failed to load tabula model '%s'", location), e);
      }

      CACHE.put(location, Optional.ofNullable(model));
      return model;
   }

   private static InputStream getModelJsonStream(ResourceLocation location, InputStream file) throws IOException {
      ZipInputStream zip = new ZipInputStream(file);

      ZipEntry entry;
      while ((entry = zip.getNextEntry()) != null) {
         if (entry.getName().equals("model.json")) {
            return zip;
         }
      }

      throw new IOException("No model.json present in " + location.getPath() + ".tbl");
   }
}
