package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.interaction.key.KeyIndex;
import com.fiskmods.heroes.util.Phase;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.world.entity.LivingEntity;

/**
 * O escudo de energia (Doutor Estranho, Capitão Átomo...): o shield_timer abre e fecha o escudo em 10 ticks e o
 * shield_blocking_timer o põe na frente em 5, enquanto o botão de usar item (direito) está apertado. Sem toggle, o
 * escudo segue a tecla.
 * Port: o keyBindUseItem do cliente virou o proxy.isKeyDown(KeyIndex.USE), para a classe não tocar no Minecraft.
 * STUB(port): o bloqueio em si (dano e projéteis contra o escudo) entra com o combate dos poderes.
 */
public class ModifierShield extends Modifier {
   public static final String KEY = "SHIELD";

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END) {
         if (enabled && entity.level().isClientSide && FiskHeroes.proxy.isClientPlayer(entity)) {
            boolean flag = FiskHeroes.proxy.isKeyDown(KeyIndex.USE);
            if (!entry.get(PowerProperty.IS_TOGGLE)) {
               flag = hero.isKeyPressed(entity, "SHIELD");
               Vars.SHIELD.set(entity, flag).sync();
            }

            Vars.SHIELD_BLOCKING.set(entity, flag).sync();
         }

         SHHelper.incr(Vars.SHIELD_TIMER, entity, 10.0F, Vars.SHIELD.get(entity));
         SHHelper.incr(Vars.SHIELD_BLOCKING_TIMER, entity, 5.0F, Vars.SHIELD_BLOCKING.get(entity));
      }
   }
}
