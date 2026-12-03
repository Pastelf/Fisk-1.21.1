package com.fiskmods.heroes.gametest;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.data.var.Vars;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * O soco carregado do Crossbones (ModifierChargedPunch): o modo de soco abre o punchmode_timer em 5 ticks (é ele que
 * abre a manopla, a textura composta crossbones_gauntlets); agachado, o soco carrega em 3 ticks e fica carregado.
 */
@GameTestHolder(FiskHeroes.MODID)
@PrefixGameTestTemplate(false)
public class ChargedPunchGameTests {
   @GameTest(template = "empty")
   public static void punchModeOpensAndCharges(GameTestHelper helper) {
      ServerPlayer player = SuitGameTests.playerWearing(helper, "fiskheroes:crossbones");
      SuitGameTests.tick(player, 2);
      helper.assertTrue(Vars.PUNCHMODE_TIMER.get(player) == 0.0F, "o modo de soco começou aberto");
      Vars.PUNCHMODE.set(player, true);
      SuitGameTests.tick(player, 6);
      helper.assertTrue(Vars.PUNCHMODE_TIMER.get(player) == 1.0F, "o modo de soco não abriu: " + Vars.PUNCHMODE_TIMER.get(player));
      helper.assertTrue(Vars.PUNCH_CHARGE.get(player) == 0.0F, "o soco carregou sem agachar");
      player.setShiftKeyDown(true);
      SuitGameTests.tick(player, 4);
      helper.assertTrue(Vars.PUNCH_CHARGED.get(player), "agachado, o soco não ficou carregado: " + Vars.PUNCH_CHARGE.get(player));
      player.setShiftKeyDown(false);
      Vars.PUNCHMODE.set(player, false);
      SuitGameTests.tick(player, 6);
      helper.assertTrue(Vars.PUNCHMODE_TIMER.get(player) == 0.0F, "o modo de soco não fechou: " + Vars.PUNCHMODE_TIMER.get(player));
      player.discard();
      helper.succeed();
   }
}
