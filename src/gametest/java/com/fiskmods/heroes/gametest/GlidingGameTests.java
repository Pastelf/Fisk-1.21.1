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
 * O planar (ModifierGliding, no lugar do LivingEntity.travel pelo MixinLivingEntity, antes do voo), com o Batman DCEU
 * (o batsuit: planar sem propulsão, speed/lift/gravity 1). Olhando para a frente, a descida para em cerca de 0,15
 * bloco por tick (0,98 × 0,9 × (v − 0,02) = v), e o que ele perde de queda vira velocidade para a frente.
 */
@GameTestHolder(FiskHeroes.MODID)
@PrefixGameTestTemplate(false)
public class GlidingGameTests {
   @GameTest(template = "empty")
   public static void glidingSlowsTheFallAndMovesForward(GameTestHelper helper) {
      ServerPlayer player = SuitGameTests.playerWearing(helper, "fiskheroes:batman_dceu");
      player.setYRot(0.0F); // olhando para +Z
      player.setXRot(0.0F);
      player.setYHeadRot(0.0F);
      SuitGameTests.tick(player, 1);

      // Planando: em 20 ticks, cai bem menos que em queda livre e anda para a frente.
      Vars.GLIDING.set(player, true);
      Vec3 start = helper.absoluteVec(new Vec3(1.5, 8.5, 1.5));
      player.moveTo(start.x, start.y, start.z);
      player.setYRot(0.0F);
      player.setXRot(0.0F);
      player.setDeltaMovement(Vec3.ZERO);
      SuitGameTests.tick(player, 20);
      double fell = start.y - player.getY();
      helper.assertTrue(fell > 0.5 && fell < 3.0, "planando, devia cair entre 0,5 e 3 blocos em 20 ticks, caiu " + fell);
      helper.assertTrue(player.getZ() - start.z > 0.5, "planando, devia ir para a frente (+Z), andou " + (player.getZ() - start.z));
      double vy = player.getDeltaMovement().y;
      helper.assertTrue(vy < 0.0 && vy > -0.2, "a descida devia ficar perto de -0,15 por tick, está em " + vy);
      helper.assertTrue(player.fallDistance == 0.0F, "planando, a queda devia ficar zerada");
      helper.assertTrue(Vars.GLIDING_TIMER.get(player) == 1.0F, "o gliding_timer não chegou a 1: " + Vars.GLIDING_TIMER.get(player));
      helper.assertTrue(Vars.WING_ANIMATION_TIMER.get(player) == 1.0F, "o wing_animation_timer não chegou a 1");

      // Olhando para baixo (45°), mergulha e ganha velocidade.
      player.setXRot(45.0F);
      double before = player.getDeltaMovement().length();
      SuitGameTests.tick(player, 5);
      helper.assertTrue(player.getDeltaMovement().length() > before, "mergulhando, devia ganhar velocidade");

      // Sem o planar, cai como sempre.
      Vars.GLIDING.set(player, false);
      player.moveTo(start.x, start.y, start.z);
      player.setXRot(0.0F);
      player.setDeltaMovement(Vec3.ZERO);
      SuitGameTests.tick(player, 10); // em queda livre, uns 4 blocos em 10 ticks (o chão da estrutura fica a 3,5)
      helper.assertTrue(start.y - player.getY() > 2.0, "sem o planar, devia cair mais de 2 blocos em 10 ticks, caiu " + (start.y - player.getY()));
      SuitGameTests.tick(player, 10);
      helper.assertTrue(Vars.GLIDING_TIMER.get(player) == 0.0F, "o gliding_timer não fechou");
      player.discard();
      helper.succeed();
   }
}
