package com.fiskmods.heroes.client;

import com.fiskmods.heroes.client.pack.json.beam.JsonBeam;
import com.fiskmods.heroes.client.pack.json.trail.JsonTrail;
import com.fiskmods.heroes.pack.HeroPackEngine;
import java.io.IOException;
import java.io.StringReader;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import com.fiskmods.heroes.client.pack.json.hero.ResourceVarTx;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceProvider;

/**
 * STUB(port): só o rastro do Velocity 9 (usado como padrão por quem não tem rastro próprio), os feixes padrão dos
 * poderes e as texturas compostas (o cache dos valores e o registro das geradas). O resource pack dos heropacks, os
 * sons do Velocity 9, os modelos fixos (sombrero...) e o resto do
 * SHResourceHandler entram com os assets (Fase 6).
 * Port: o rastro e os feixes são recarregados junto com os renderers (HeroRendererLoader.load).
 */
public class SHResourceHandler {
   private static final String FALLBACK_V9 = "{\"fade\":10,\"lightning\":{\"color\":0xFF4D00,\"density\":6,\"differ\":0.435}}";
   private static final String MISSING_BEAM = "{\"aspects\":[{\"type\":\"LASER\",\"core\":{},\"bloom\":{}}]}";
   private static final String[] BEAMS = {"heat_vision", "energy_projection", "charged_beam", "energy_discharge", "lightning_cast", "repulsor_blast"};
   private static JsonTrail trailV9;
   /** Port: os seis campos beamHeatVision, beamEnergyProj... do original, pelo nome do arquivo. */
   private static final Map<String, JsonBeam> beams = new HashMap<>();
   /** Port: era o campo resourceValues da instância. */
   private static final WeakHashMap<Entity, Map<ItemStack, Map<ResourceVarTx, ResourceLocation>>> RESOURCE_VALUES = new WeakHashMap<>();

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

   public static void loadBeams(ResourceProvider manager) {
      for (String name : BEAMS) {
         loadBeam(manager, name);
      }
   }

   public static void loadBeam(ResourceProvider manager, String name) {
      ResourceLocation location = ResourceLocation.fromNamespaceAndPath("fiskheroes", name);
      beams.remove(name);

      try {
         beams.put(name, JsonBeam.READER.read(manager, location));
      } catch (IOException e) {
         HeroPackEngine.LOGGER.warn("Using fallback beam renderer for {}", location, e);
         beams.put(name, readFallbackBeam(manager, location));
      }
   }

   private static JsonBeam readFallbackBeam(ResourceProvider manager, ResourceLocation location) {
      try {
         return JsonBeam.READER.read(manager, new StringReader(MISSING_BEAM), location);
      } catch (Exception e) {
         throw new RuntimeException(
            "An error was caught while reading the fallback beam renderer, something has gone horribly, horribly wrong! (Please contact your local FiskFille.)",
            e
         );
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

   /** Port: antes do primeiro carregamento (por exemplo nos testes), fica o feixe reserva. */
   private static JsonBeam getBeam(String name) {
      return beams.computeIfAbsent(name, k -> readFallbackBeam(null, null)); // sem local: fora do cache
   }

   public static JsonBeam getHeatVisionBeam() {
      return getBeam("heat_vision");
   }

   public static JsonBeam getEnergyProjBeam() {
      return getBeam("energy_projection");
   }

   public static JsonBeam getChargedBeam() {
      return getBeam("charged_beam");
   }

   public static JsonBeam getEnergyManipBeam() {
      return getBeam("energy_discharge");
   }

   public static JsonBeam getLightningBeam() {
      return getBeam("lightning_cast");
   }

   public static JsonBeam getRepulsorBeam() {
      return getBeam("repulsor_blast");
   }

   /**
    * O valor de uma textura composta não dinâmica, calculado uma vez por tick para cada entidade e item (o cache é
    * limpo no fim do tick do cliente).
    */
   public static ResourceLocation compute(ResourceVarTx tx, Entity entity, ItemStack stack) {
      return RESOURCE_VALUES.computeIfAbsent(entity, k -> new HashMap<>())
         .computeIfAbsent(stack, k -> new HashMap<>())
         .computeIfAbsent(tx, k -> k.compute(entity, stack));
   }

   public static void onClientTick() {
      RESOURCE_VALUES.values().forEach(Map::clear);
   }

   /**
    * Registra uma textura gerada (as compostas com "in"/"out") no TextureManager, na thread de render.
    * Port: era o manager.loadTexture, chamado no load dos renderers. Sem o Minecraft (nos testes), não faz nada.
    */
   public static void registerTexture(ResourceLocation location, AbstractTexture texture) {
      Minecraft mc = Minecraft.getInstance();
      if (mc != null) {
         RenderSystem.recordRenderCall(() -> mc.getTextureManager().register(location, texture));
      }
   }
}
