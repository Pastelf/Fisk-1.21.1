package com.fiskmods.heroes.pack;

import com.fiskmods.heroes.Version;
import com.fiskmods.heroes.VersionFormat;
import com.fiskmods.heroes.pack.exception.HeroPackException;
import com.fiskmods.heroes.pack.exception.HeroPackMinVersionException;
import com.fiskmods.heroes.pack.exception.HeroPackVersionException;
import java.io.IOException;
import java.io.Reader;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/**
 * Informações de um heropack (heropack.json).
 * Port: no original havia dois caminhos, um para zip (ZipFile) e outro para pasta; agora os dois viram um Path raiz
 * (o zip é aberto como FileSystem), e o jar do mod entra pelo mesmo caminho.
 * STUB(port): o "flattenZip" (zips com uma pasta a mais) e o ícone do pack ficam pra depois.
 */
public class HeroPackInfo extends AbstractHeroPackInfo {
   protected String domain;
   protected String name;
   protected String description = "";
   protected String minVersion;
   protected int version;

   public HeroPackInfo(Path file) {
      super(file);
   }

   @Override
   public String getDomain() {
      return this.domain;
   }

   @Override
   public String getName() {
      return this.name;
   }

   @Override
   public String getDescription() {
      return this.description;
   }

   @Override
   public int getVersion() {
      return this.version;
   }

   @Override
   public String getMinVersion() {
      return this.minVersion;
   }

   /** Pasta com heropack.json, ou arquivo .zip/.jar. */
   public static boolean isPackFile(Path path) {
      String s = path.getFileName() != null ? path.getFileName().toString() : "";
      if (Files.isDirectory(path)) {
         return !s.equals(".bin") && !s.equals(".deselected");
      }
      return Files.isRegularFile(path) && (s.endsWith(".zip") || s.endsWith(".jar"));
   }

   public boolean isValid() {
      return Files.isDirectory(this.fileLocation) ? Files.exists(this.fileLocation.resolve("heropack.json")) : isPackFile(this.fileLocation);
   }

   public boolean discover(ReloadContainer reload) throws Exception {
      if (!this.isValid()) {
         return false;
      }

      if (Files.isDirectory(this.fileLocation)) {
         return this.discoverFromRoot(this.fileLocation, reload);
      }

      try (FileSystem fs = FileSystems.newFileSystem(URI.create("jar:" + this.fileLocation.toUri()), Map.of())) {
         return this.discoverFromRoot(fs.getPath("/"), reload);
      }
   }

   protected boolean discoverFromRoot(Path root, ReloadContainer reload) throws Exception {
      Path pack = root.resolve("heropack.json");
      if (!Files.exists(pack)) {
         if (isEmpty(root)) {
            HeroPackEngine.warnWithPath2(this.getFileName(), "HeroPack '{}' appears to be empty!", this.getFileName());
         } else {
            HeroPackEngine.warnWithPath2(this.getFileName(), "HeroPack '{}' is missing a heropack.json!", this.getFileName());
         }
         return false;
      }

      this.loadProperties(Files.newBufferedReader(pack, StandardCharsets.UTF_8));
      if (reload != null) {
         this.onDiscover(root, reload);
      }
      return true;
   }

   private static boolean isEmpty(Path root) throws IOException {
      try (DirectoryStream<Path> s = Files.newDirectoryStream(root)) {
         return !s.iterator().hasNext();
      }
   }

   protected void onDiscover(Path root, ReloadContainer reload) throws Exception {
   }

   protected void onLoadProperties(Map<?, ?> properties) throws Exception {
   }

   private void loadProperties(Reader reader) throws HeroPackException {
      try (reader) {
         Map<?, ?> properties = HeroPack.GSON.fromJson(reader, Map.class);
         this.domain = String.valueOf(properties.get("domain"));
         if (properties.get("domain") == null || this.domain.isEmpty()) {
            throw new IllegalStateException("heropack.json file is missing required field 'domain'!");
         }

         this.name = String.valueOf(properties.get("name"));
         if (properties.get("name") == null || this.name.isEmpty()) {
            throw new IllegalStateException("heropack.json file is missing required field 'name'!");
         }

         if (properties.containsKey("description")) {
            this.description = String.valueOf(properties.get("description"));
         }

         if (properties.containsKey("packFormat")) {
            Object obj = properties.get("packFormat");
            String s = String.valueOf(obj instanceof Number ? ((Number)obj).intValue() : obj);

            try {
               this.version = Integer.parseInt(s);
            } catch (NumberFormatException var11) {
               throw new IllegalStateException(String.format("heropack.json file failed to parse required field 'version': '%s' is not an integer", s));
            }
         }

         VersionFormat.CURRENT.validate(this.name, this.version);
         if (properties.containsKey("minVersion")) {
            Version.CURRENT.validate(this.name, this.minVersion = String.valueOf(properties.get("minVersion")));
         }

         this.onLoadProperties(properties);
      } catch (HeroPackMinVersionException | HeroPackVersionException e) {
         throw e;
      } catch (Exception e) {
         throw new HeroPackException("Reading heropack.json failed!", e);
      }
   }
}
