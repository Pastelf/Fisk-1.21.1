package com.fiskmods.heroes.gametest;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.SHResourceHandler;
import com.fiskmods.heroes.client.pack.json.trail.JsonTrail;
import com.fiskmods.heroes.common.entity.effect.EntitySpeedBlur;
import com.fiskmods.heroes.common.hero.speedster.TrailHandler;
import com.fiskmods.heroes.util.Phase;
import java.util.LinkedList;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Fase 5, rastro: o TrailHandler deixa um ponto do rastro a cada passo maior que a largura do corpo (+10%), na posição
 * anterior, com no máximo "fade" pontos, e os pontos somem depois de "fade" ticks. Sem supervelocidade, nada.
 * (No jogo isto roda no cliente; aqui o jogador é o do servidor, e o rastro é o do Velocity 9, porque o servidor não
 * carrega os renderers.)
 */
@GameTestHolder(FiskHeroes.MODID)
@PrefixGameTestTemplate(false)
public class FlashTrailGameTests {
   @GameTest(template = "empty")
   public static void trailFollowsTheSpeedster(GameTestHelper helper) {
      TrailHandler.clear();
      ServerPlayer player = SuitGameTests.playerWearing(helper, "fiskheroes:the_flash");
      JsonTrail trail = SHResourceHandler.getV9Trail();
      Vec3 start = player.position();

      // parado ou sem supervelocidade: nenhum ponto
      TrailHandler.tick(player, trail, Phase.START, false);
      moveTo(player, start.add(1, 0, 0));
      TrailHandler.tick(player, trail, Phase.START, false);
      helper.assertTrue(TrailHandler.getTrail(player).isEmpty(), "sem supervelocidade o rastro apareceu");

      // correndo 1 bloco por tick (a largura do jogador é 0,6): um ponto por tick, no lugar de onde ele saiu
      TrailHandler.tick(player, trail, Phase.START, true);
      for (int i = 1; i <= 15; i++) {
         Vec3 prev = player.position();
         moveTo(player, start.add(1 + i, 0, 0));
         TrailHandler.tick(player, trail, Phase.START, true);
         LinkedList<EntitySpeedBlur> list = TrailHandler.getTrail(player);
         helper.assertTrue(list.size() == Math.min(i, trail.fade), "passo " + i + ": " + list.size() + " pontos");
         helper.assertTrue(list.getLast().getPosition().distanceTo(prev) < 1.0E-6, "o ponto novo não ficou onde o jogador estava");
      }

      // passos menores que 0,66 bloco se somam: dois de 0,4 fazem um ponto
      int size = TrailHandler.getTrail(player).size();
      EntitySpeedBlur last = TrailHandler.getTrail(player).getLast();
      moveTo(player, player.position().add(0.4, 0, 0));
      TrailHandler.tick(player, trail, Phase.START, true);
      helper.assertTrue(TrailHandler.getTrail(player).getLast() == last, "um passo de 0,4 já deixou ponto");
      moveTo(player, player.position().add(0.4, 0, 0));
      TrailHandler.tick(player, trail, Phase.START, true);
      helper.assertTrue(TrailHandler.getTrail(player).getLast() != last && TrailHandler.getTrail(player).size() == size, "dois passos de 0,4 não deixaram ponto");

      // os pontos somem depois de "fade" ticks
      for (int i = 0; i <= trail.fade; i++) {
         TrailHandler.onClientTick();
      }

      helper.assertTrue(TrailHandler.getTrail(player).isEmpty(), "o rastro não sumiu: " + TrailHandler.getTrail(player).size());
      TrailHandler.clear();
      player.discard();
      helper.succeed();
   }

   private static void moveTo(ServerPlayer player, Vec3 pos) {
      player.xo = player.getX();
      player.yo = player.getY();
      player.zo = player.getZ();
      player.setPos(pos);
   }
}
