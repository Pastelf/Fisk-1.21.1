package com.fiskmods.heroes.client.render.hero;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.pack.js.hero.AnimationHolder;
import com.fiskmods.heroes.client.pack.js.hero.HolderAccess;
import com.fiskmods.heroes.client.pack.json.hero.SlotType;
import com.fiskmods.heroes.common.data.var.Vars;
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
            // sem js.load: carregar as animações cria o modelo do cliente (ModelPart), que o servidor dedicado não carrega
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


   /**
    * Fase 5, animações: com um Flash de verdade, a animação da máscara (remove_cowl) recebe o mask_open_timer2 (0
    * fechada, 0,5 no meio, e 0 de novo com ela toda aberta) e a da corrida (speedster_sprint) recebe o
    * dyn/speed_sprint_timer. O efeito delas no modelo fica no teste de unidade (HeroRenderersTest), porque o servidor
    * dos GameTests não carrega as classes de modelo do cliente.
    */
   @GameTest(template = "empty")
   public static void flashAnimationsReadThePlayerData(GameTestHelper helper) throws Exception {
      HeroIteration flash = HeroIteration.get("fiskheroes:the_flash");
      JSHeroRenderer.READER.clearCache();
      JSHeroRenderer js = JSHeroRenderer.READER.read(RESOURCES, flash.getRegistryName(), flash.getName());
      // sem js.load: carregar as animações cria o modelo do cliente (ModelPart), que o servidor dedicado não carrega
      AnimationHolder mask = js.customAnimations.get("flash.MASK");
      AnimationHolder sprint = js.customAnimations.get("speedster.SPRINT");
      ServerPlayer player = SuitGameTests.playerWearing(helper, "fiskheroes:the_flash");
      SuitGameTests.tick(player, 1);

      helper.assertTrue(HolderAccess.isActive(mask, player) && HolderAccess.isActive(sprint, player), "animações do Flash inativas");
      helper.assertTrue(HolderAccess.getData(mask, player)[0] == 0.0F, "máscara fechada com dado " + HolderAccess.getData(mask, player)[0]);
      Vars.MASK_OPEN_TIMER2.set(player, 0.5F);
      helper.assertTrue(HolderAccess.getData(mask, player)[0] == 0.5F, "máscara pela metade com dado " + HolderAccess.getData(mask, player)[0]);
      Vars.MASK_OPEN_TIMER2.set(player, 1.0F);
      helper.assertTrue(HolderAccess.getData(mask, player)[0] == 0.0F, "máscara aberta com dado " + HolderAccess.getData(mask, player)[0]);
      helper.assertTrue(HolderAccess.getData(sprint, player)[0] == 0.0F, "parado, a corrida recebeu " + HolderAccess.getData(sprint, player)[0]);
      player.discard();
      helper.succeed();
   }
}
