package com.fiskmods.heroes.gametest;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.data.var.Vars;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Os timers que a propriedade opacity lê: a intangibilidade da Visão abre o intangibility_timer em 10 ticks (o traje
 * fica a meia opacidade), e a forma de sombra do Obsidian abre o shadowform_timer em 5 ticks e deixa o herói invisível.
 */
@GameTestHolder(FiskHeroes.MODID)
@PrefixGameTestTemplate(false)
public class OpacityGameTests {
   @GameTest(template = "empty")
   public static void intangibilityFadesIn(GameTestHelper helper) {
      ServerPlayer player = SuitGameTests.playerWearing(helper, "fiskheroes:vision");
      SuitGameTests.tick(player, 2);
      helper.assertTrue(Vars.INTANGIBILITY_TIMER.get(player) == 0.0F, "a Visão começou intangível");
      Vars.INTANGIBLE.set(player, true);
      SuitGameTests.tick(player, 5);
      float half = Vars.INTANGIBILITY_TIMER.get(player);
      helper.assertTrue(half > 0.0F && half < 1.0F, "o timer não está no meio: " + half);
      SuitGameTests.tick(player, 6);
      helper.assertTrue(Vars.INTANGIBILITY_TIMER.get(player) == 1.0F, "a intangibilidade não abriu: " + Vars.INTANGIBILITY_TIMER.get(player));
      Vars.INTANGIBLE.set(player, false);
      SuitGameTests.tick(player, 11);
      helper.assertTrue(Vars.INTANGIBILITY_TIMER.get(player) == 0.0F, "a intangibilidade não fechou: " + Vars.INTANGIBILITY_TIMER.get(player));
      player.discard();
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void shadowFormHidesTheHero(GameTestHelper helper) {
      ServerPlayer player = SuitGameTests.playerWearing(helper, "fiskheroes:obsidian");
      SuitGameTests.tick(player, 2);
      player.igniteForSeconds(5.0F);
      Vars.SHADOWFORM.set(player, true);
      SuitGameTests.tick(player, 6);
      helper.assertTrue(Vars.SHADOWFORM_TIMER.get(player) == 1.0F, "a forma de sombra não abriu: " + Vars.SHADOWFORM_TIMER.get(player));
      helper.assertTrue(player.isInvisible(), "na forma de sombra, o herói não ficou invisível");
      helper.assertTrue(player.getRemainingFireTicks() <= 0, "a forma de sombra não apagou o fogo");
      Vars.SHADOWFORM.set(player, false);
      SuitGameTests.tick(player, 6);
      helper.assertTrue(Vars.SHADOWFORM_TIMER.get(player) == 0.0F, "a forma de sombra não fechou: " + Vars.SHADOWFORM_TIMER.get(player));
      player.discard();
      helper.succeed();
   }
}
