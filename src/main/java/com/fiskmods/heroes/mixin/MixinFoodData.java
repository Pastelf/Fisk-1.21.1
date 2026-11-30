package com.fiskmods.heroes.mixin;

import com.fiskmods.heroes.asm.ASMHooks;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Era o transformer de FoodStats.onUpdate (gancho getHealRate): o modifier "regeneration" divide o intervalo da
 * regeneração natural pelo fator. Port: na 1.21 há também a regeneração rápida com saturação (a cada 10 ticks), que
 * não existia na 1.7.10; o fator vale para as duas. O 80 da fome (dano por inanição) fica como está.
 */
@Mixin(FoodData.class)
public abstract class MixinFoodData {
   @ModifyExpressionValue(method = "tick", at = @At(value = "CONSTANT", args = "intValue=10"))
   private int fiskheroes$saturatedHealRate(int rate, @Local(argsOnly = true) Player player) {
      return ASMHooks.getHealRate(player, rate);
   }

   @ModifyExpressionValue(method = "tick", at = @At(value = "CONSTANT", args = "intValue=80", ordinal = 0))
   private int fiskheroes$healRate(int rate, @Local(argsOnly = true) Player player) {
      return ASMHooks.getHealRate(player, rate);
   }
}
