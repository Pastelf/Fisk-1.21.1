package com.fiskmods.heroes.gametest;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.attribute.SHAttributes;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Fase 4: o Flash dentro de um mundo de verdade (o tick do traje, os atributos e a supervelocidade). */
@GameTestHolder(FiskHeroes.MODID)
@PrefixGameTestTemplate(false)
public class FlashGameTests {
   private static final String FLASH = "fiskheroes:the_flash";

   @GameTest(template = "empty")
   public static void wearingTheSuitMakesYouTheFlash(GameTestHelper helper) {
      ServerPlayer player = SuitGameTests.playerWearing(helper, FLASH);
      SuitGameTests.tick(player, 2);
      Hero hero = HeroTracker.get(player);
      helper.assertTrue(hero != null && FLASH.equals(hero.getName()), "o jogador devia estar vestido de Flash, está de " + hero);
      // 4 barras de velocidade do traje (BASE_SPEED_LEVELS 4) e nenhuma natural ainda
      helper.assertTrue(Vars.SPEED.get(player) == 4, "nível de velocidade devia ser 4, é " + Vars.SPEED.get(player));
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void superSpeedChangesMovementSpeedAndStepHeight(GameTestHelper helper) {
      ServerPlayer player = SuitGameTests.playerWearing(helper, FLASH);
      SuitGameTests.tick(player, 2);
      double baseSpeed = player.getAttributeValue(Attributes.MOVEMENT_SPEED);
      double baseStep = player.getAttributeValue(Attributes.STEP_HEIGHT);

      Vars.SPEEDING.set(player, true);
      SuitGameTests.tick(player, 2);
      AttributeModifier mod = player.getAttribute(Attributes.MOVEMENT_SPEED).getModifier(SHAttributes.UUID_SPEEDSTER_MOD);
      helper.assertTrue(mod != null, "faltou o modificador de supervelocidade");
      // velocidade máxima = nível 4 × 50 = 200 (temperatura normal); o original somava 0,0049467960817423 × (200 − 20)
      double expected = 0.0049467960817423 * (200.0 - 20.0);
      helper.assertTrue(Math.abs(mod.amount() - expected) < 1.0E-6, "modificador devia ser " + expected + ", é " + mod.amount());
      helper.assertTrue(player.getAttributeValue(Attributes.MOVEMENT_SPEED) > baseSpeed * 5, "o Flash devia ficar bem mais rápido");
      // o passo do speedster é 1 bloco na conta da 1.7.10 (0,5 a mais que o padrão)
      helper.assertTrue(Math.abs(player.getAttributeValue(Attributes.STEP_HEIGHT) - (baseStep + 0.5)) < 1.0E-6, "passo devia subir 0,5");

      Vars.SPEEDING.set(player, false);
      SuitGameTests.tick(player, 2);
      helper.assertTrue(player.getAttribute(Attributes.MOVEMENT_SPEED).getModifier(SHAttributes.UUID_SPEEDSTER_MOD) == null, "o modificador devia sair");
      helper.assertTrue(Math.abs(player.getAttributeValue(Attributes.STEP_HEIGHT) - baseStep) < 1.0E-6, "o passo devia voltar");
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void takingTheSuitOffClearsSpeed(GameTestHelper helper) {
      ServerPlayer player = SuitGameTests.playerWearing(helper, FLASH);
      SuitGameTests.tick(player, 2);
      Vars.SPEEDING.set(player, true);
      SuitGameTests.tick(player, 2);
      player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, net.minecraft.world.item.ItemStack.EMPTY);
      SuitGameTests.tick(player, 3);
      helper.assertTrue(HeroTracker.get(player) == null, "sem o peitoral não há traje");
      helper.assertTrue(player.getAttribute(Attributes.MOVEMENT_SPEED).getModifier(SHAttributes.UUID_SPEEDSTER_MOD) == null, "a supervelocidade devia acabar sem o traje");
      helper.succeed();
   }
}
