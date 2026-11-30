package com.fiskmods.heroes.client;

import com.fiskmods.heroes.client.pack.json.trail.JsonTrail;
import com.fiskmods.heroes.pack.HeroPackEngine;
import java.io.IOException;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceProvider;

/**
 * STUB(port): só o rastro do Velocity 9 (usado como padrão por quem não tem rastro próprio). O resource pack dos
 * heropacks, os sons do Velocity 9, a recarga dos recursos e o resto do SHResourceHandler entram com os assets (Fase 6).
 * Port: o rastro é recarregado junto com os renderers (HeroRendererLoader.load).
 */
public class SHResourceHandler {
   private static final String FALLBACK_V9 = "{\"fade\":10,\"lightning\":{\"color\":0xFF4D00,\"density\":6,\"differ\":0.435}}";
   private static JsonTrail trailV9;

   public static void loadV9Trail(ResourceProvider manager) {
      ResourceLocation location = ResourceLocation.fromNamespaceAndPath("fiskheroes", "velocity_nine");
      trailV9 = null;

      try {
         trailV9 = JsonTrail.READER.read(manager, location);
      } catch (IOException e) {
         HeroPackEngine.LOGGER.warn("Using fallback trail renderer for {}", location, e);

         try {
            trailV9 = JsonTrail.READER.read(manager, FALLBACK_V9, location);
         } catch (Exception e1) {
            throw new RuntimeException(
               "An error was caught while reading the fallback trail renderer, something has gone horribly, horribly wrong! (Please contact your local FiskFille.)",
               e1
            );
         }
      }
   }

   public static JsonTrail getV9Trail() {
      if (trailV9 == null) {
         try {
            // Port: antes do primeiro carregamento (por exemplo nos testes), fica o rastro reserva.
            trailV9 = JsonTrail.READER.read(null, FALLBACK_V9, ResourceLocation.fromNamespaceAndPath("fiskheroes", "velocity_nine"));
         } catch (IOException e) {
            throw new RuntimeException(e);
         }
      }

      return trailV9;
   }
}
