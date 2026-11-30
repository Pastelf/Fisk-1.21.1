package com.fiskmods.heroes.client;

import com.fiskmods.heroes.client.pack.HPObjectReader;
import com.fiskmods.heroes.client.pack.json.model.JsonModel;
import com.fiskmods.heroes.client.animation.fsk.FskAnimation;
import com.fiskmods.heroes.client.pack.json.trail.JsonTrail;
import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.client.render.hero.HeroRendererJS;
import com.fiskmods.heroes.client.render.hero.JSHeroRenderer;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.pack.HeroPackEngine;
import java.io.FileNotFoundException;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceProvider;

/**
 * Lê os renderers (renderers/heroes/*.js) de todas as iterações de herói carregadas.
 * Port: no original cada renderer rodava numa thread com tempo limite (heroRendererTimeout), contra laço infinito nos
 * scripts; aqui roda direto. A barra de progresso do FML (ProgressManager) também saiu. O formato antigo em JSON
 * (JsonHeroRenderer) não é lido: nenhum herói do mod usa.
 * STUB(port): os renderers dos heropacks da pasta fiskheroes/ (precisam do resource pack próprio, SHResourceHandler),
 * os renderers do Caçador de Marte (HeroRendererMartianManhunter) e o tempo limite.
 */
public class HeroRendererLoader {
   private static final Map<ResourceLocation, Boolean> TEXTURE_EXISTS = new HashMap<>();
   private static ResourceProvider textureSource;

   public static void load(ResourceProvider manager) {
      HeroRenderer.REGISTRY.clear();
      JSHeroRenderer.READER.clearCache();
      FskAnimation.clearCache();
      JsonTrail.READER.clearCache();
      JsonModel.clearCache();
      HPObjectReader.clearAllCaches();
      SHResourceHandler.loadV9Trail(manager);
      SHResourceHandler.loadBeams(manager);
      TEXTURE_EXISTS.clear();
      textureSource = manager;
      ModelBipedMultiLayer.invalidate();
      long start = System.currentTimeMillis();

      for (HeroIteration iter : HeroIteration.getValues()) {
         String name = iter.getName();
         if (!loadHeroRenderer(manager, iter.getDomain(), name, iter.getRegistryName())) {
            HeroPackEngine.LOGGER.warn("Using fallback Hero model for {}", iter.getRegistryName());
            HeroRenderer.register(name, HeroRenderer.DEFAULT);
         }
      }

      loadTextures(manager);
      HeroPackEngine.LOGGER.info("Loaded {} Hero renderers in {} ms", HeroRenderer.REGISTRY.size(), System.currentTimeMillis() - start);
   }

   public static void loadTextures(ResourceProvider manager) {
      for (Entry<String, HeroRenderer> e : HeroRenderer.REGISTRY.entrySet()) {
         HeroPackEngine.INSTANCE.currentDomain = e.getValue().domain;

         try {
            e.getValue().loadTextures(manager);
         } catch (Exception ex) {
            HeroPackEngine.LOGGER.warn("Using fallback Hero model for {}", e.getKey(), ex);
            e.setValue(HeroRenderer.DEFAULT);
         }
      }

      HeroPackEngine.INSTANCE.currentDomain = null;
   }

   public static boolean loadHeroRenderer(ResourceProvider manager, String domain, String name, ResourceLocation location) {
      HeroPackEngine.INSTANCE.currentDomain = domain;

      try {
         JSHeroRenderer js = JSHeroRenderer.READER.read(manager, location, name);
         HeroRenderer.register(name, new HeroRendererJS(domain, js));
         return true;
      } catch (FileNotFoundException e) {
         // Port: aqui o original tentava o formato antigo em JSON.
         HeroPackEngine.LOGGER.debug("No hero renderer for {}", location);
      } catch (Exception e) {
         HeroPackEngine.LOGGER.error("Failed to load hero renderer {}", location, e);
      } finally {
         HeroPackEngine.INSTANCE.currentDomain = null;
      }

      return false;
   }

   /**
    * Port: um traje cuja textura não está nos recursos usa o modelo e a textura da armadura vanilla, em vez da textura
    * "faltando" roxa e preta. STUB(port): por enquanto só as texturas do Flash foram copiadas.
    */
   public static boolean textureExists(ResourceLocation location) {
      return location != null && textureSource != null && TEXTURE_EXISTS.computeIfAbsent(location, t -> textureSource.getResource(t).isPresent());
   }
}
