package com.fiskmods.heroes.pack;

import com.fiskmods.heroes.common.Navigator;
import java.util.ArrayList;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Motor dos heropacks.
 * STUB(port): sons, marketplace e sync com o servidor ficam pra depois.
 */
public enum HeroPackEngine {
   INSTANCE;

   public static final Logger LOGGER = LogManager.getLogger("HeroPackEngine");
   public static final String HEROPACKS_DIR = "fiskheroes/";
   private final List<HeroPackEngine.ReloadWarning> warnings = new ArrayList<>();
   private final Navigator navigator = new Navigator();
   public String currentDomain;

   private java.nio.file.Path packDir;

   /**
    * Carrega os heropacks (os do jar do mod e os da pasta fiskheroes/ do jogo).
    * Port: no original rodava no início do servidor dedicado e no cliente; aqui roda no setup comum.
    * STUB(port): sons, avisos no chat e sync com o servidor.
    */
   public void init(java.nio.file.Path gameDir) {
      this.warnings.clear();
      this.navigator.reset();
      try {
         HeroPackLoader.INSTANCE.reload(this.packDir = gameDir.resolve(HEROPACKS_DIR), false, null);
      } catch (Exception e) {
         LOGGER.error("Falha ao carregar os heropacks", e);
      }
      if (!this.warnings.isEmpty()) {
         LOGGER.warn("{} aviso(s) ao carregar os heropacks", this.warnings.size());
      }
      // Port: no cliente, os renderers dos trajes dependem dos heróis carregados (o original refazia os recursos).
      com.fiskmods.heroes.FiskHeroes.proxy.onHeroPacksLoaded();
   }

   public java.nio.file.Path getPackDir() {
      return this.packDir;
   }

   public static String getCurrentDomain() {
      return INSTANCE.currentDomain != null ? INSTANCE.currentDomain : "fiskheroes";
   }

   public static HeroPackEngine.ReloadWarning warn(String message, Object... args) {
      HeroPackEngine.ReloadWarning w = new HeroPackEngine.ReloadWarning(String.format(message.replace("{}", "%s"), args), "???");
      LOGGER.warn(message, args);
      INSTANCE.warnings.add(w);
      return w;
   }

   public static HeroPackEngine.ReloadWarning warnWithPath2(String path, String message, Object... args) {
      String s = message;
      if (!path.isEmpty()) {
         s = message + " (" + path + ")";
      }

      HeroPackEngine.ReloadWarning w = new HeroPackEngine.ReloadWarning(String.format(message.replace("{}", "%s"), args), path);
      LOGGER.warn(s, args);
      INSTANCE.warnings.add(w);
      return w;
   }

   public static HeroPackEngine.ReloadWarning warnWithPath(String message, Object... args) {
      return warnWithPath2(getNavigator().path(), message, args);
   }

   public static Navigator getNavigator() {
      return INSTANCE.navigator;
   }

   public static List<HeroPackEngine.ReloadWarning> getWarnings() {
      return INSTANCE.warnings;
   }

   public static class ReloadWarning {
      public final String message;
      public final String path;
      private String details;

      public ReloadWarning(String message, String path) {
         this.message = message;
         this.path = path;
      }

      public String getDetails() {
         return this.details;
      }

      public void setDetails(String s) {
         this.details = s;
      }

      public void setDetails(String s, Object... args) {
         this.setDetails(String.format(s, args));
      }

      @Override
      public String toString() {
         return this.message + (this.path.isEmpty() ? "" : " (" + this.path + ")") + (this.details != null ? "\n" + this.details : "");
      }
   }

   public static enum ResourceReloadScope {
      RESOURCES(true, false),
      SOUNDS(false, true),
      ALL(true, true);

      public final boolean resources;
      public final boolean sounds;

      private ResourceReloadScope(boolean resources, boolean sounds) {
         this.resources = resources;
         this.sounds = sounds;
      }

      public static HeroPackEngine.ResourceReloadScope get(boolean resources, boolean sounds) {
         return resources && sounds ? ALL : (resources ? RESOURCES : (sounds ? SOUNDS : null));
      }
   }
}
