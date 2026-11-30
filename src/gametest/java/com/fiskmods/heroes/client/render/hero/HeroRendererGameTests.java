package com.fiskmods.heroes.client.render.hero;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.pack.json.hero.SlotType;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.gametest.SuitGameTests;
import com.fiskmods.heroes.pack.accessor.entity.JSEntity;
import java.io.FileNotFoundException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Fase 5, traje no corpo: o render() e a escolha de textura dos renderers de todas as iterações rodam sem erro com um
 * jogador de verdade, vestido com o traje (o teste de unidade só tem o jogador "nulo", sem entidade).
 */
@GameTestHolder(FiskHeroes.MODID)
@PrefixGameTestTemplate(false)
public class HeroRendererGameTests {
   /** O servidor não carrega assets/; os scripts vêm de src/main/resources (propriedade definida no build.gradle). */
   private static final ResourceProvider RESOURCES = location -> {
      Path path = Path.of(System.getProperty("fiskheroes.projectDir"), "src/main/resources/assets", location.getNamespace(), location.getPath());
      return Files.isRegularFile(path) ? Optional.of(new Resource(null, () -> Files.newInputStream(path))) : Optional.empty();
   };

   @GameTest(template = "empty", timeoutTicks = 400)
   public static void allRenderersRunWithARealPlayer(GameTestHelper helper) {
      JSHeroRenderer.READER.clearCache();
      List<String> failures = new ArrayList<>();
      int ran = 0;
      for (HeroIteration iter : HeroIteration.getValues()) {
         ServerPlayer player = SuitGameTests.playerWearing(helper, iter.hero.getName());
         SuitGameTests.tick(player, 1);
         JSEntity entity = JSEntity.wrap(player);
         try {
            JSHeroRenderer js = JSHeroRenderer.READER.read(RESOURCES, iter.getRegistryName(), iter.getName());
            js.load(RESOURCES);
            for (SlotType slot : SlotType.values()) {
               for (boolean hand : new boolean[]{false, true}) {
                  js.getScript().invoke("render", entity, slot.name(), hand);
               }

               if (js.texture != null) {
                  js.texture.apply(entity, slot.name());
               }

               if (js.lights != null) {
                  js.lights.apply(entity, slot.name());
               }
            }

            ran++;
         } catch (FileNotFoundException e) {
            // iteração sem renderer próprio: usa o padrão
         } catch (Exception e) {
            failures.add(iter.getName() + ": " + e);
         }

         player.discard();
      }

      helper.assertTrue(failures.isEmpty(), "renderers com erro:\n" + String.join("\n", failures));
      helper.assertTrue(ran >= 100, "só " + ran + " renderers rodaram");
      helper.succeed();
   }
}
