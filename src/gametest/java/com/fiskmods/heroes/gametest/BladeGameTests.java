package com.fiskmods.heroes.gametest;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.data.var.Vars;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Fase 5, efeito shield: a lâmina do Agent Liberty (ModifierBlade) abre o blade_timer em 8 ticks com a lâmina ligada e
 * fecha com ela desligada. É o blade_timer que o renderer usa no unfold do escudo.
 */
@GameTestHolder(FiskHeroes.MODID)
@PrefixGameTestTemplate(false)
public class BladeGameTests {
   @GameTest(template = "empty")
   public static void bladeTimerOpensAndCloses(GameTestHelper helper) {
      ServerPlayer player = SuitGameTests.playerWearing(helper, "fiskheroes:agent_liberty");
      SuitGameTests.tick(player, 2);
      helper.assertTrue(Vars.BLADE_TIMER.get(player) == 0.0F, "a lâmina começou aberta");
      Vars.BLADE.set(player, true);
      SuitGameTests.tick(player, 4);
      float half = Vars.BLADE_TIMER.get(player);
      helper.assertTrue(half > 0.0F && half < 1.0F, "com a lâmina ligada por 4 ticks, o blade_timer devia estar no meio, está em " + half);
      SuitGameTests.tick(player, 6);
      helper.assertTrue(Vars.BLADE_TIMER.get(player) == 1.0F, "a lâmina não abriu toda: " + Vars.BLADE_TIMER.get(player));
      Vars.BLADE.set(player, false);
      SuitGameTests.tick(player, 10);
      helper.assertTrue(Vars.BLADE_TIMER.get(player) == 0.0F, "a lâmina não fechou: " + Vars.BLADE_TIMER.get(player));
      player.discard();
      helper.succeed();
   }
}
