package com.fiskmods.heroes.gametest;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.data.var.Vars;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * O voo controlado (ModifierControlledFlight, no lugar do LivingEntity.travel pelo MixinLivingEntity), com o Caçador de
 * Marte (speed 0,1, boostSpeed 0,25): voando, ele paira no ar em vez de cair, o flight_timer abre em 10 ticks e,
 * correndo, dispara na direção do olhar; sem o voo, cai como sempre.
 */
@GameTestHolder(FiskHeroes.MODID)
@PrefixGameTestTemplate(false)
public class FlightGameTests {
   @GameTest(template = "empty")
   public static void flightHoversAndBoosts(GameTestHelper helper) {
      ServerPlayer player = SuitGameTests.playerWearing(helper, "fiskheroes:martian_manhunter_comics");
      player.setYRot(0.0F); // olhando para +Z
      player.setXRot(0.0F);
      player.setYHeadRot(0.0F);
      SuitGameTests.tick(player, 1);

      // Pairando: meio bloco acima do chão, não cai.
      Vars.FLYING.set(player, true);
      Vec3 start = helper.absoluteVec(new Vec3(1.5, 1.5, 1.5));
      player.moveTo(start.x, start.y, start.z);
      player.setDeltaMovement(Vec3.ZERO);
      SuitGameTests.tick(player, 10);
      helper.assertTrue(Math.abs(player.getY() - start.y) < 0.1, "voando, devia pairar em " + start.y + ", está em " + player.getY());
      helper.assertTrue(Vars.FLIGHT_TIMER.get(player) == 1.0F, "o flight_timer não chegou a 1 em 10 ticks: " + Vars.FLIGHT_TIMER.get(player));
      helper.assertTrue(player.fallDistance == 0.0F, "voando, a queda devia ficar zerada");

      // Correndo: dispara para a frente com o boostSpeed (0,25 × escala^0,25 × 0,99 de arrasto no fim do tick; o Caçador
      // de Marte é um pouco maior que o normal).
      player.setSprinting(true);
      player.setDeltaMovement(Vec3.ZERO);
      SuitGameTests.tick(player, 1);
      double z = player.getDeltaMovement().z;
      double expected = 0.25 * Math.pow((double)Vars.SCALE.get(player), 0.25) * 0.99;
      helper.assertTrue(Math.abs(z - expected) < 1.0E-3, "o impulso devia dar " + expected + " para a frente, deu " + z);
      helper.assertTrue(Vars.FLIGHT_BOOST_TIMER.get(player) > 0.0F, "o flight_boost_timer não subiu");
      player.setSprinting(false);

      // Sem o voo, cai até o chão.
      Vars.FLYING.set(player, false);
      player.moveTo(start.x, start.y, start.z);
      player.setDeltaMovement(Vec3.ZERO);
      SuitGameTests.tick(player, 10);
      helper.assertTrue(player.getY() < start.y - 0.4, "sem o voo, devia cair até o chão, está em " + player.getY());
      SuitGameTests.tick(player, 10);
      helper.assertTrue(Vars.FLIGHT_TIMER.get(player) == 0.0F, "o flight_timer não fechou");
      player.discard();
      helper.succeed();
   }
}
