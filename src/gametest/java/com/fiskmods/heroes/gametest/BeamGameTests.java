package com.fiskmods.heroes.gametest;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.data.var.Vars;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Fase 5, feixes: a visão de calor do Caçador de Marte (ModifierHeatVision) liga o heat_vision_timer em 4 ticks e o
 * raio dos olhos acha o bloco da frente: o HEAT_VISION_LENGTH (o comprimento que o desenho do feixe usa) é a distância
 * dos olhos até a parede da frente (a barreira da estrutura) ou, olhando para baixo, até o chão.
 */
@GameTestHolder(FiskHeroes.MODID)
@PrefixGameTestTemplate(false)
public class BeamGameTests {
   @GameTest(template = "empty")
   public static void heatVisionMeasuresTheBeam(GameTestHelper helper) {
      ServerPlayer player = SuitGameTests.playerWearing(helper, "fiskheroes:martian_manhunter_comics");
      player.setYRot(0.0F); // olhando para +Z
      player.setXRot(0.0F);
      player.setYHeadRot(0.0F);
      SuitGameTests.tick(player, 2);
      helper.assertTrue(Vars.HEAT_VISION_TIMER.get(player) == 0.0F, "a visão de calor começou ligada");

      Vars.HEAT_VISION.set(player, true);
      SuitGameTests.tick(player, 1);

      // A estrutura do teste é cercada de barreiras: olhando para a frente, o raio para na primeira.
      SuitGameTests.tick(player, 3);
      double ahead = Vars.HEAT_VISION_LENGTH.get(player);
      BlockPos pos = BlockPos.containing(player.getEyePosition()).south();
      while (helper.getLevel().getBlockState(pos).isAir()) {
         pos = pos.south();
      }

      double wall = pos.getZ() - player.getEyePosition().z;
      helper.assertTrue(Math.abs(ahead - wall) < 1.0E-3, "o raio devia parar na parede a " + wall + ", parou a " + ahead);
      helper.assertTrue(Vars.HEAT_VISION_TIMER.get(player) == 1.0F, "o heat_vision_timer não chegou a 1 em 4 ticks: " + Vars.HEAT_VISION_TIMER.get(player));

      // Olhando para baixo, para no chão: a altura dos olhos.
      player.setXRot(90.0F);
      SuitGameTests.tick(player, 1);
      double down = Vars.HEAT_VISION_LENGTH.get(player);
      helper.assertTrue(Math.abs(down - player.getEyeHeight()) < 1.0E-3, "olhando para baixo, o raio devia ter " + player.getEyeHeight() + ", tem " + down);

      Vars.HEAT_VISION.set(player, false);
      SuitGameTests.tick(player, 4);
      helper.assertTrue(Vars.HEAT_VISION_TIMER.get(player) == 0.0F, "a visão de calor não desligou");
      player.discard();
      helper.succeed();
   }
}
