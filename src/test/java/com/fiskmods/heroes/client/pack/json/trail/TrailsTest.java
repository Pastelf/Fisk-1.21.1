package com.fiskmods.heroes.client.pack.json.trail;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fiskmods.heroes.client.CameraHandler;
import com.fiskmods.heroes.client.SHResourceHandler;
import com.fiskmods.heroes.client.render.hero.property.RenderPropCameraShake;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceProvider;
import org.junit.jupiter.api.Test;

/** Fase 5, rastro e tremor da câmera: os rastros (models/trails) carregam com herança e constantes, e o tremor tem as contas do original. */
class TrailsTest {
   private static final List<String> BASES = List.of("lightning_base", "lightning_comics");
   static final ResourceProvider RESOURCES = location -> {
      Path path = Path.of(System.getProperty("fiskheroes.projectDir"), "src/main/resources/assets", location.getNamespace(), location.getPath());
      return Files.isRegularFile(path) ? Optional.of(new Resource(null, () -> Files.newInputStream(path))) : Optional.empty();
   };

   @Test
   void allTrailsLoad() throws Exception {
      JsonTrail.READER.clearCache();
      Path dir = Path.of(System.getProperty("fiskheroes.projectDir"), "src/main/resources/assets/fiskheroes/models/trails");
      List<String> failures = new ArrayList<>();
      int count = 0;
      try (Stream<Path> files = Files.list(dir)) {
         for (Path file : files.toList()) {
            String name = file.getFileName().toString().replace(".json", "");
            try {
               JsonTrail trail = JsonTrail.read(RESOURCES, "fiskheroes:" + name);
               assertNotNull(trail.fade);
               count++;
            } catch (Exception e) {
               // as bases (lightning_base, lightning_comics) usam @COLOR sem definir: só valem como "parent", como no original
               if (BASES.contains(name) && String.valueOf(e.getMessage()).contains("Unresolved variable")) {
                  continue;
               }

               failures.add(name + ": " + e);
            }
         }
      }

      assertTrue(failures.isEmpty(), "rastros com erro:\n" + String.join("\n", failures));
      assertEquals(17 - BASES.size(), count);
   }

   @Test
   void lightningGoldInheritsTheBase() throws Exception {
      JsonTrail.READER.clearCache();
      JsonTrail gold = JsonTrail.read(RESOURCES, "fiskheroes:lightning_gold");
      assertEquals(10, gold.fade, "fade herdado do lightning_base");
      assertNotNull(gold.lightning);
      assertNull(gold.flicker);
      JsonTrailLightning lightning = gold.lightning.get();
      assertEquals(0xFF4D00, lightning.getColor(), "a constante @COLOR resolvida");
      assertEquals(6, lightning.getDensity());
      assertEquals(0.435F, lightning.getDiffer(), 1.0E-6F);
      assertEquals(1.0F, lightning.getOpacity(), 1.0E-6F);
      assertEquals(1.0, lightning.getVecColor().x, 1.0E-6);
      assertEquals(0x4D / 255.0, lightning.getVecColor().y, 1.0E-6);

      JsonTrail pink = JsonTrail.read(RESOURCES, "fiskheroes:lightning_zoom_pink");
      assertEquals(0xFF6BFF, pink.flicker.get().getColor());
      assertEquals(ResourceLocation.parse("fiskheroes:textures/heroes/zoom_pink_heart.png"), pink.particles.getTexture());
      assertTrue(RESOURCES.getResource(pink.particles.getTexture()).isPresent(), "falta a textura do coração");
   }

   @Test
   void velocityNineTrailLoads() {
      SHResourceHandler.loadV9Trail(RESOURCES);
      assertEquals(0x0059FF, SHResourceHandler.getV9Trail().lightning.get().getColor());
   }

   /** Parado, o tremor da câmera é zero; com fator, gira até 3 × fator × vel^intensidade e é o mesmo no mesmo tick. */
   @Test
   void cameraShakeMath() {
      RenderPropCameraShake shake = new RenderPropCameraShake();
      assertNull(CameraHandler.getShake(shake, 2.0, 10));

      shake.factor = 1.0F;
      shake.intensity = 0.05F;
      float max = (float)Math.pow(2.0, 0.05);
      float[] a = CameraHandler.getShake(shake, 2.0, 10);
      float[] b = CameraHandler.getShake(shake, 2.0, 10);
      assertNotNull(a);
      for (int i = 0; i < 3; i++) {
         assertTrue(a[i] >= -max - 1.0E-4F && a[i] <= 3 * max + 1.0E-4F, "giro " + a[i] + " fora do limite");
         assertEquals(a[i], b[i], 1.0E-6F, "o tremor muda dentro do mesmo tick");
      }
   }
}
