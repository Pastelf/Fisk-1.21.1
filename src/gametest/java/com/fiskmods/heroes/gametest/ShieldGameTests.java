package com.fiskmods.heroes.gametest;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.data.var.Vars;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Fase 5, efeito lines: o escudo do Doutor Estranho (ModifierShield) abre o shield_timer em 10 ticks e o põe na frente
 * (shield_blocking_timer) em 5. São os timers que o renderer usa nas duas mandalas do escudo.
 */
@GameTestHolder(FiskHeroes.MODID)
@PrefixGameTestTemplate(false)
public class ShieldGameTests {
   @GameTest(template = "empty")
   public static void shieldTimersOpenAndClose(GameTestHelper helper) {
      ServerPlayer player = SuitGameTests.playerWearing(helper, "fiskheroes:doctor_strange");
      SuitGameTests.tick(player, 2);
      helper.assertTrue(Vars.SHIELD_TIMER.get(player) == 0.0F, "o escudo começou aberto");
      Vars.SHIELD.set(player, true);
      SuitGameTests.tick(player, 5);
      float half = Vars.SHIELD_TIMER.get(player);
      helper.assertTrue(half > 0.0F && half < 1.0F, "com o escudo ligado por 5 ticks, o shield_timer devia estar no meio, está em " + half);
      SuitGameTests.tick(player, 6);
      helper.assertTrue(Vars.SHIELD_TIMER.get(player) == 1.0F, "o escudo não abriu todo: " + Vars.SHIELD_TIMER.get(player));
      Vars.SHIELD_BLOCKING.set(player, true);
      SuitGameTests.tick(player, 6);
      helper.assertTrue(Vars.SHIELD_BLOCKING_TIMER.get(player) == 1.0F, "o escudo não foi para a frente: " + Vars.SHIELD_BLOCKING_TIMER.get(player));
      Vars.SHIELD.set(player, false);
      Vars.SHIELD_BLOCKING.set(player, false);
      SuitGameTests.tick(player, 11);
      helper.assertTrue(Vars.SHIELD_TIMER.get(player) == 0.0F && Vars.SHIELD_BLOCKING_TIMER.get(player) == 0.0F, "o escudo não fechou");
      player.discard();
      helper.succeed();
   }
}
