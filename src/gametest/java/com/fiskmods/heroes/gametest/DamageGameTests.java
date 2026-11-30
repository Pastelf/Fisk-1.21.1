package com.fiskmods.heroes.gametest;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.damage.CustomDamageSourceSH;
import com.fiskmods.heroes.common.damage.DamageSourceSH;
import com.fiskmods.heroes.common.damage.EntityDamageSourceSH;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.util.FiskServerUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Fontes de dano do mod: os tipos de dano registrados por datapack (data/fiskheroes/damage_type), as tags que vêm da
 * instância (fogo, mágico e explosão pela fração do perfil, projétil, absoluto) e o dano dos feixes.
 */
@GameTestHolder(FiskHeroes.MODID)
@PrefixGameTestTemplate(false)
public class DamageGameTests {
   @GameTest(template = "empty")
   public static void damageSourcesUseTheRegisteredTypes(GameTestHelper helper) {
      ServerPlayer player = helper.makeMockServerPlayerInLevel();

      EntityDamageSourceSH burn = ModDamageSources.BURN.apply(player);
      helper.assertTrue(burn.getMsgId().equals("fiskheroes.burn"), "mensagem do BURN: " + burn.getMsgId());
      helper.assertTrue(burn.is(DamageTypeTags.IS_FIRE) && burn.is(DamageTypeTags.IS_PROJECTILE), "o BURN devia ser fogo e projétil");
      helper.assertTrue(burn.isIndirect() && burn.getEntity() == player, "o BURN devia ser indireto e do jogador");

      // Mesmo tipo registrado ("magic"), flags diferentes: o chicote também queima.
      EntityDamageSourceSH whip = ModDamageSources.ELDRITCH_WHIP.apply(player);
      EntityDamageSourceSH magic = ModDamageSources.MAGIC.apply(player);
      helper.assertTrue(whip.typeHolder().equals(magic.typeHolder()), "o chicote e a magia deviam ter o mesmo tipo");
      helper.assertTrue(whip.is(DamageTypeTags.IS_FIRE) && !magic.is(DamageTypeTags.IS_FIRE), "só o chicote devia ser fogo");
      helper.assertTrue(FiskServerUtils.isMagicDamage(magic) && magic.is(DamageTypeTags.WITCH_RESISTANT_TO), "a magia devia ser mágica");
      helper.assertTrue(!FiskServerUtils.isMeleeDamage(magic), "a magia não é corpo a corpo");

      // As flags fixas também estão nas tags do tipo registrado.
      helper.assertTrue(ModDamageSources.FREEZE.apply(player).is(DamageTypeTags.BYPASSES_EFFECTS), "o FREEZE devia ser absoluto");
      DamageSourceSH press = ModDamageSources.BULLET_PRESS.apply(helper.getLevel());
      helper.assertTrue(press.getMsgId().equals("fiskheroes.bulletPress") && press.is(DamageTypeTags.BYPASSES_ARMOR), "a prensa devia ignorar a armadura");
      DamageSource vanilla = new DamageSource(press.typeHolder());
      helper.assertTrue(vanilla.is(DamageTypeTags.BYPASSES_ARMOR) && vanilla.is(DamageTypeTags.BYPASSES_EFFECTS), "faltam as tags no tipo bullet_press");
      helper.assertTrue(new DamageSource(burn.typeHolder()).is(DamageTypeTags.IS_FIRE), "falta a tag is_fire no tipo burn");

      // Mensagens de morte: a do tipo e a que o script escolhe.
      Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, 3, 1, 3);
      String key = ((TranslatableContents)burn.getLocalizedDeathMessage(zombie).getContents()).getKey();
      helper.assertTrue(key.equals("death.attack.fiskheroes.burn"), "mensagem de morte do BURN: " + key);
      String custom = ((TranslatableContents)new CustomDamageSourceSH(helper.getLevel(), "my.death").getLocalizedDeathMessage(zombie).getContents()).getKey();
      helper.assertTrue(custom.equals("my.death"), "mensagem de morte do script: " + custom);
      player.discard();
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void heatVisionBurnsTargetsAndSmeltsBlocks(GameTestHelper helper) {
      ServerPlayer player = SuitGameTests.playerWearing(helper, "fiskheroes:martian_manhunter_comics");
      player.setYRot(0.0F); // olhando para +Z
      player.setXRot(0.0F);
      player.setYHeadRot(0.0F);
      SuitGameTests.tick(player, 1);

      // Um zumbi 1 bloco à frente (a estrutura do teste é cercada de barreiras): a cabeça dele fica na altura dos olhos do jogador.
      Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, 1, 1, 2);
      zombie.moveTo(player.getX(), zombie.getY(), player.getZ() + 1.0, 0.0F, 0.0F);
      float health = zombie.getHealth();
      Vars.HEAT_VISION.set(player, true);
      SuitGameTests.tick(player, 1);

      DamageSource source = zombie.getLastDamageSource();
      helper.assertTrue(zombie.getHealth() < health, "a visão de calor não feriu o zumbi (vida " + zombie.getHealth() + ", raio " + Vars.HEAT_VISION_LENGTH.get(player) + ")");
      helper.assertTrue(source != null && source.getMsgId().equals("fiskheroes.burn") && source.getEntity() == player, "fonte do dano: " + source);
      helper.assertTrue(!zombie.isOnFire(), "o COOK_ENTITY devia apagar o fogo de quem não estava queimando");

      // Olhando para baixo, a areia do chão vira vidro (GriefRules.HEATVISION ligada: derrete tudo).
      zombie.discard();
      BlockPos floor = BlockPos.containing(player.position()).below();
      helper.getLevel().setBlockAndUpdate(floor, Blocks.SAND.defaultBlockState());
      helper.getLevel().setBlockAndUpdate(floor.above(), Blocks.AIR.defaultBlockState());
      player.setXRot(90.0F);
      SuitGameTests.tick(player, 1);
      helper.assertTrue(helper.getLevel().getBlockState(floor).is(Blocks.GLASS), "a areia não virou vidro: " + helper.getLevel().getBlockState(floor));

      Vars.HEAT_VISION.set(player, false);
      player.discard();
      helper.succeed();
   }
}
