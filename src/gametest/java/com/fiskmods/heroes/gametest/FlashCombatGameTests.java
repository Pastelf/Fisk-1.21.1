package com.fiskmods.heroes.gametest;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.asm.ASMHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Fase 4: dano, queda e os poderes passivos do Flash (speed_force). */
@GameTestHolder(FiskHeroes.MODID)
@PrefixGameTestTemplate(false)
@SuppressWarnings("removal")
public class FlashCombatGameTests {
   private static final String FLASH = "fiskheroes:the_flash";

   private static ServerPlayer survival(ServerPlayer player) {
      player.setGameMode(GameType.SURVIVAL);
      player.getAbilities().invulnerable = false;
      player.getAbilities().mayfly = false;
      player.setHealth(player.getMaxHealth());
      return player;
   }

   @GameTest(template = "empty", timeoutTicks = 200)
   public static void fallResistanceTakesFourBlocksOff(GameTestHelper helper) {
      ServerPlayer plain = survival(helper.makeMockServerPlayerInLevel());
      ServerPlayer flash = survival(SuitGameTests.playerWearing(helper, FLASH));
      SuitGameTests.tick(flash, 2);
      // o jogador recém-entrado fica 60 ticks invulnerável (spawnInvulnerableTime, que só desce com o tempo do mundo)
      helper.runAfterDelay(65, () -> {
         plain.causeFallDamage(10.0F, 1.0F, plain.damageSources().fall());
         flash.causeFallDamage(10.0F, 1.0F, flash.damageSources().fall());
         float lostPlain = plain.getMaxHealth() - plain.getHealth();
         float lostFlash = flash.getMaxHealth() - flash.getHealth();
         // 10 blocos: 7 de dano normal; FALL_RESISTANCE 4 do Flash tira 4 blocos da queda → 3
         helper.assertTrue(lostPlain == 7.0F, "sem traje a queda devia tirar 7, tirou " + lostPlain);
         helper.assertTrue(lostFlash == 3.0F, "com o Flash a queda devia tirar 3, tirou " + lostFlash);
         helper.succeed();
      });
   }

   @GameTest(template = "empty")
   public static void punchDamageUsesTheSuit(GameTestHelper helper) {
      ServerPlayer flash = survival(SuitGameTests.playerWearing(helper, FLASH));
      SuitGameTests.tick(flash, 30);
      Pig pig = helper.spawn(EntityType.PIG, new BlockPos(1, 1, 1));
      float before = pig.getHealth();
      flash.attack(pig);
      float lost = before - pig.getHealth();
      // soco sem arma: 1 do vanilla + PUNCH_DAMAGE 4,5 do Flash
      helper.assertTrue(Math.abs(lost - 5.5F) < 1.0E-4F, "o soco do Flash devia tirar 5,5, tirou " + lost);
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void speedForcePassives(GameTestHelper helper) {
      ServerPlayer flash = survival(SuitGameTests.playerWearing(helper, FLASH));
      SuitGameTests.tick(flash, 2);
      // potion_immunity: náusea, veneno e wither saem no tick seguinte
      flash.addEffect(new MobEffectInstance(MobEffects.POISON, 200));
      flash.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 200));
      SuitGameTests.tick(flash, 1);
      helper.assertTrue(!flash.hasEffect(MobEffects.POISON), "o Flash é imune a veneno");
      helper.assertTrue(flash.hasEffect(MobEffects.MOVEMENT_SPEED), "efeitos fora da lista continuam");
      // regeneration com fator 4: a cura natural vem a cada 20 ticks em vez de 80
      helper.assertTrue(ASMHooks.getHealRate(flash, 80) == 20, "intervalo de cura devia ser 20, é " + ASMHooks.getHealRate(flash, 80));
      helper.succeed();
   }
}
