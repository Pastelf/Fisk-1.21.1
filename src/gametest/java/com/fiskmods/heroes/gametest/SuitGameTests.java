package com.fiskmods.heroes.gametest;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.ItemHeroArmor;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;

/** Ajuda dos GameTests: jogador de teste com um traje vestido, tickado à mão. */
public final class SuitGameTests {
   private SuitGameTests() {
   }

   @SuppressWarnings("removal")
   public static ServerPlayer playerWearing(GameTestHelper helper, String heroName) {
      ServerPlayer player = helper.makeMockServerPlayerInLevel();
      player.setPos(helper.absoluteVec(new net.minecraft.world.phys.Vec3(1.5, 1.0, 1.5)));
      Hero hero = Hero.getHeroFromName(heroName);
      if (hero == null) {
         throw new IllegalStateException("herói não carregado: " + heroName);
      }

      HeroIteration iter = hero.getDefault();
      for (int i = 0; i < 4; i++) {
         if (hero.hasPieceOfSet(i)) {
            ItemStack stack = ItemHeroArmor.create(ItemHeroArmor.piece(i), iter, false);
            EquipmentSlot slot = ((ArmorItem)stack.getItem()).getEquipmentSlot();
            player.setItemSlot(slot, stack);
         }
      }

      return player;
   }

   /** O jogador de teste não tem conexão de verdade, então o servidor não o ticka sozinho. */
   public static void tick(ServerPlayer player, int ticks) {
      for (int i = 0; i < ticks; i++) {
         player.doTick();
      }
   }
}
