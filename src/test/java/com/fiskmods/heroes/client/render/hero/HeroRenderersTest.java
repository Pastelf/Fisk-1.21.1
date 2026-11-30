package com.fiskmods.heroes.client.render.hero;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.pack.json.hero.SlotType;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.pack.TestPacks;
import com.fiskmods.heroes.pack.accessor.entity.JSPlayer;
import java.io.FileNotFoundException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceProvider;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * Fase 5, traje no corpo: os renderers (renderers/heroes/*.js) de todas as iterações carregam e rodam o init() sem
 * erro, e o do Flash escolhe as texturas e as partes certas para cada peça.
 */
class HeroRenderersTest {
   /** Lê direto de src/main/resources, como o resource pack do mod no jogo. */
   static final ResourceProvider RESOURCES = location -> {
      Path path = Path.of(System.getProperty("fiskheroes.projectDir"), "src/main/resources/assets", location.getNamespace(), location.getPath());
      return Files.isRegularFile(path) ? Optional.of(new Resource(null, () -> Files.newInputStream(path))) : Optional.empty();
   };

   @BeforeAll
   static void init() throws Exception {
      TestPacks.reloadDefault();
      JSHeroRenderer.READER.clearCache();
   }

   @Test
   void allRenderersLoad() throws Exception {
      List<String> failures = new ArrayList<>();
      int loaded = 0;
      for (HeroIteration iter : HeroIteration.getValues()) {
         try {
            JSHeroRenderer js = JSHeroRenderer.READER.read(RESOURCES, iter.getRegistryName(), iter.getName());
            js.load(RESOURCES);
            loaded++;
         } catch (FileNotFoundException e) {
            // iteração sem renderer próprio: usa o padrão, como no original
         } catch (Exception e) {
            failures.add(iter.getName() + ": " + e);
         }
      }

      assertTrue(failures.isEmpty(), "renderers com erro:\n" + String.join("\n", failures));
      // 130 scripts, menos os 16 externos e os 3 que só servem de base (hero_basic, iron_man_base, killer_frost_base, spider_man_base)
      assertTrue(loaded >= 100, "só " + loaded + " renderers carregaram");
   }

   @Test
   void flashPicksTexturesAndParts() throws Exception {
      HeroIteration flash = HeroIteration.get("fiskheroes:the_flash");
      assertNotNull(flash, "o Flash não carregou");
      JSHeroRenderer js = JSHeroRenderer.READER.read(RESOURCES, flash.getRegistryName(), flash.getName());
      js.load(RESOURCES);

      ResourceLocation layer1 = ResourceLocation.parse("fiskheroes:textures/heroes/the_flash_layer1.png");
      ResourceLocation layer2 = ResourceLocation.parse("fiskheroes:textures/heroes/the_flash_layer2.png");
      // máscara fechada (o jogador nulo responde 0 para mask_open_timer2): capacete na layer1, calça na layer2
      assertEquals(layer1, texture(js, SlotType.HELMET));
      assertEquals(layer1, texture(js, SlotType.CHESTPLATE));
      assertEquals(layer2, texture(js, SlotType.LEGGINGS));
      assertEquals(layer1, texture(js, SlotType.BOOTS));
      assertTrue(RESOURCES.getResource(layer1).isPresent() && RESOURCES.getResource(layer2).isPresent(), "faltam as texturas do Flash");

      // as partes do hero_basic, que o Flash estende
      assertArrayEquals(parts(BodyPart.HEAD, BodyPart.HEADWEAR), shown(js, SlotType.HELMET));
      assertArrayEquals(parts(BodyPart.BODY, BodyPart.RIGHT_ARM, BodyPart.LEFT_ARM), shown(js, SlotType.CHESTPLATE));
      assertArrayEquals(parts(BodyPart.BODY, BodyPart.RIGHT_LEG, BodyPart.LEFT_LEG), shown(js, SlotType.LEGGINGS));
      assertArrayEquals(parts(BodyPart.RIGHT_LEG, BodyPart.LEFT_LEG), shown(js, SlotType.BOOTS));
      assertTrue(js.fixHatLayer[SlotType.HELMET.ordinal()], "o capacete do Flash achata a camada do chapéu");
      assertEquals("%s_1", js.itemIcons[1]);
   }

   private static ResourceLocation texture(JSHeroRenderer js, SlotType slot) {
      return js.getResources().getResource(null, (net.minecraft.world.item.ItemStack)null, js.texture.apply(JSPlayer.NULL, slot.name()));
   }

   private static boolean[] shown(JSHeroRenderer js, SlotType slot) {
      boolean[] b = new boolean[BodyPart.values().length];
      for (BodyPart part : BodyPart.values()) {
         b[part.ordinal()] = js.showModel[part.ordinal()][slot.ordinal()];
      }
      return b;
   }

   private static boolean[] parts(BodyPart... parts) {
      boolean[] b = new boolean[BodyPart.values().length];
      for (BodyPart part : parts) {
         b[part.ordinal()] = true;
      }
      return b;
   }
}
