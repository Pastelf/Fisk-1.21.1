package com.fiskmods.heroes.pack;

import java.nio.file.Path;

/**
 * Port: o local do pack era um java.io.File; agora é um Path, que serve tanto para pastas e zips da pasta
 * fiskheroes/ quanto para o jar do mod (sistema de arquivos do FML).
 * STUB(port): o ícone do pack (HashedBufferedImage) volta com a GUI de heropacks.
 */
public abstract class AbstractHeroPackInfo {
   public final Path fileLocation;

   public AbstractHeroPackInfo(Path file) {
      this.fileLocation = file;
   }

   public String getFileName() {
      Path name = this.fileLocation.getFileName();
      return name != null ? name.toString() : this.fileLocation.toString();
   }

   public abstract String getDomain();

   public abstract String getName();

   public abstract String getDescription();

   public abstract int getVersion();

   public String getMinVersion() {
      return null;
   }
}
