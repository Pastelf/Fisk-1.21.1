package com.fiskmods.heroes.gametest;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.event.TickrateHandler;
import com.fiskmods.heroes.common.hero.speedster.SpeedsterHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Fase 4, camada 4: câmera lenta (tick rate) e o speedster grudando no chão ao descer. */
@GameTestHolder(FiskHeroes.MODID)
@PrefixGameTestTemplate(false)
public class FlashSlowMotionGameTests {
   private static final String FLASH = "fiskheroes:the_flash";

   /**
    * O /forceslow muda o tick rate do servidor nas mesmas contas do original (1 → 4 ticks/s, 0,5 → 12, 2 → 2) e 0 volta
    * aos 20. Os outros GameTests rodam junto, então o caminho "todos em câmera lenta" não dá para isolar aqui; o
    * forceSlow usa o mesmo updateServerTickrate.
    */
   @GameTest(template = "empty", timeoutTicks = 200)
   public static void forceSlowChangesServerTickrate(GameTestHelper helper) {
      MinecraftServer server = helper.getLevel().getServer();
      float[][] steps = {{1.0F, 4.0F}, {0.5F, 12.0F}, {2.0F, 2.0F}, {0.0F, 20.0F}};
      step(helper, server, steps, 0);
   }

   private static void step(GameTestHelper helper, MinecraftServer server, float[][] steps, int i) {
      TickrateHandler.setForceSlow(steps[i][0]);
      helper.runAfterDelay(2, () -> {
         float rate = server.tickRateManager().tickrate();
         if (rate != steps[i][1]) {
            TickrateHandler.setForceSlow(0.0F);
            helper.fail("forceSlow " + steps[i][0] + " devia dar " + steps[i][1] + " ticks/s, deu " + rate);
         } else if (i + 1 < steps.length) {
            step(helper, server, steps, i + 1);
         } else {
            helper.succeed();
         }
      });
   }

   @GameTest(template = "empty")
   public static void slowMotionKeyMarksThePlayer(GameTestHelper helper) {
      ServerPlayer player = SuitGameTests.playerWearing(helper, FLASH);
      SuitGameTests.tick(player, 2);
      Vars.SLOW_MOTION.set(player, true);
      SuitGameTests.tick(player, 2);
      helper.assertTrue(Vars.SLOW_MOTION.get(player), "o Flash devia poder ligar a câmera lenta");
      player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, net.minecraft.world.item.ItemStack.EMPTY);
      SuitGameTests.tick(player, 3);
      helper.assertFalse(Vars.SLOW_MOTION.get(player), "sem o traje a câmera lenta devia desligar");
      helper.assertFalse(SpeedsterHelper.areAllPlayersSlowMotion(helper.getLevel()), "este jogador já não conta como em câmera lenta");
      helper.succeed();
   }

   /** Andando de um bloco para outro 2 abaixo: com a supervelocidade o Flash desce junto; sem ela, cai aos poucos. */
   @GameTest(template = "empty")
   public static void speedsterSticksToTheGroundGoingDown(GameTestHelper helper) {
      helper.setBlock(new BlockPos(1, 1, 1), Blocks.STONE);
      helper.setBlock(new BlockPos(2, 0, 1), Blocks.AIR);
      helper.setBlock(new BlockPos(2, -1, 1), Blocks.STONE);

      double runningY = walkOffTheEdge(helper, true);
      double walkingY = walkOffTheEdge(helper, false);
      double floor = helper.absoluteVec(new Vec3(0.0, 0.0, 0.0)).y;
      helper.assertTrue(Math.abs(runningY - floor) < 1.0E-6, "correndo devia descer até o chão (" + floor + "), ficou em " + runningY);
      helper.assertTrue(walkingY > floor + 1.5, "andando não devia grudar no chão, ficou em " + walkingY);
      helper.succeed();
   }

   private static double walkOffTheEdge(GameTestHelper helper, boolean speeding) {
      ServerPlayer player = SuitGameTests.playerWearing(helper, FLASH);
      player.setPos(helper.absoluteVec(new Vec3(1.5, 2.0, 1.5)));
      SuitGameTests.tick(player, 2);
      Vars.SPEEDING.set(player, speeding);
      player.setPos(helper.absoluteVec(new Vec3(1.5, 2.0, 1.5)));
      player.setOnGround(true);
      // como no jogo: no tick em que sai da borda ainda bate no bloco de cima; a descida vem no tick seguinte
      player.move(MoverType.SELF, new Vec3(1.0, 0.0, 0.0));
      player.setOnGround(true);
      player.move(MoverType.SELF, new Vec3(0.0, -0.08, 0.0));
      double y = player.getY();
      Vars.SPEEDING.set(player, false);
      return y;
   }
}
