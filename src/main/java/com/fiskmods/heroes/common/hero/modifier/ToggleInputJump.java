package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.FiskHeroes;
import java.util.function.Consumer;
import net.minecraft.world.entity.player.Player;

public class ToggleInputJump {
   private boolean prevJumping;
   private int flyToggleTimer;

   public void tick(Player player, boolean shouldDisable, boolean disableFlying, Consumer<Boolean> c) {
      if (this.flyToggleTimer > 0) {
         this.flyToggleTimer--;
      }

      if (!shouldDisable || disableFlying && this.flyToggleTimer != 0 && player.getAbilities().flying) {
         if (FiskHeroes.proxy.getMovementInput().jump() && !this.prevJumping) {
            if (this.flyToggleTimer > 0) {
               c.accept(true);
               if (disableFlying && player.getAbilities().flying) {
                  player.getAbilities().flying = false;
                  player.onUpdateAbilities();
               }
            }

            if (this.flyToggleTimer == 0) {
               this.flyToggleTimer = 7;
            }
         }
      } else {
         c.accept(false);
      }

      this.prevJumping = FiskHeroes.proxy.getMovementInput().jump();
   }
}
