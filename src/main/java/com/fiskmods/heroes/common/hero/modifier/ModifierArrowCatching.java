package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.util.FiskServerUtils;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class ModifierArrowCatching extends Modifier {
   @Override
   public boolean canTakeDamage(LivingEntity entity, LivingEntity attacker, Hero hero, ModifierEntry entry, DamageSource source, float amount) {
      ItemStack heldItem = entity.getMainHandItem();
      Entity projectile = source.getDirectEntity();
      // STUB(port): o original também excluía os projéteis do mod (EntityProjectile), que entram na Fase 6.
      if (projectile instanceof AbstractArrow
         && heldItem.isEmpty()
         && FiskServerUtils.isEntityLookingAt(entity, projectile)
         && this.canCatchArrow(entity, projectile)) {
         if (!entity.level().isClientSide) {
            entry.dispatchSoundAtEntity(entity, SoundTrigger.CATCH);
         }

         return false;
      } else {
         return true;
      }
   }

   private boolean canCatchArrow(LivingEntity entity, Entity projectile) {
      // STUB(port): flechas especiais (EntityTrickArrow.onCaught) entram na Fase 6.
      // Port: setCurrentItemOrArmor(0, ...) era a mão principal.
      entity.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.ARROW));
      projectile.discard();
      return true;
   }
}
