package com.fiskmods.heroes.common.damage;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

/** O dano dos scripts (entity.hurt), com a mensagem de morte que o script escolhe. */
public class CustomDamageSourceSH extends DamageSourceSH {
   private final String message;

   // Port: precisa do mundo para achar o tipo de dano fiskheroes:custom.
   public CustomDamageSourceSH(Level level, String message) {
      super(level, "custom");
      this.message = message;
      this.getExtendedDamage().setIndirect();
   }

   @Override
   public Component getLocalizedDeathMessage(LivingEntity entity) {
      return Component.translatable(this.message, entity.getDisplayName());
   }
}
