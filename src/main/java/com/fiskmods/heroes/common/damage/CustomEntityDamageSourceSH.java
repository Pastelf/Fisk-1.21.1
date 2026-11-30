package com.fiskmods.heroes.common.damage;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/** O dano dos scripts com atacante (entity.hurtByAttacker), com a mensagem de morte que o script escolhe. */
public class CustomEntityDamageSourceSH extends EntityDamageSourceSH {
   private final String message;

   public CustomEntityDamageSourceSH(Entity entity, String message) {
      super("custom", entity);
      this.message = message;
      this.getExtendedDamage().setIndirect();
   }

   @Override
   public Component getLocalizedDeathMessage(LivingEntity entity) {
      return Component.translatable(this.message, entity.getDisplayName(), this.getEntity().getDisplayName());
   }
}
