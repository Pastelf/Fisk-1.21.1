package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.speedster.SpeedsterHelper;
import com.fiskmods.heroes.util.FiskServerUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.util.Mth;

public class ModifierSuperSpeed extends Modifier {
   public static final String KEY = "SUPER_SPEED";
   public static boolean speedChanged;
   private static List<AABB> collidingBoundingBoxes = new ArrayList<>();

   public ModifierSuperSpeed() {
      this.setIcon(new ModifierIcon(t -> Vars.SPEEDING.get(t), 1, 0));
   }

   @Override
   public IntConsumer onScrollWheel(Player player, Hero hero, ModifierEntry entry) {
      return Vars.SPEEDING.get(player) && hero.isKeyPressed(player, "SUPER_SPEED") ? i -> this.onScrollWheel(player, hero, entry, i) : null;
   }

   public void onScrollWheel(Player player, Hero hero, ModifierEntry entry, int scroll) {
      speedChanged = true;
      Vars.SPEED.set(player, (byte)Mth.clamp(Vars.SPEED.get(player) + scroll, 1, SpeedsterHelper.getMaxSpeedSetting(player))).sync();
   }

   @Override
   public boolean canTakeDamage(LivingEntity entity, LivingEntity attacker, Hero hero, ModifierEntry entry, DamageSource source, float amount) {
      if (entity instanceof Player
         && Vars.SPEEDING.get(entity)
         && this.isActive(entity)
         && Vars.SPEED.get(entity) > 1
         && Vars.MOVING.get(entity)
         && !(attacker instanceof Player)
         && FiskServerUtils.isMeleeDamage(source)
         && RAND.nextInt(3) != 0) {
         if (entity.invulnerableTime == 0) {
            entity.invulnerableTime = 5;
         }

         return false;
      } else {
         return true;
      }
   }

   @Override
   public boolean isActive(LivingEntity entity) {
      return Vars.SPEED.get(entity) > 0 && !StatusEffect.has(entity, StatEffect.SPEED_DAMPENER);
   }

   // STUB(port): comportamento ainda não portado: moveEntityStepDown e getCollidingBoundingBoxes (o speedster "grudar" no
   // chão na descida era um gancho do coremod em Entity.moveEntity; vira Mixin em Entity.collide)
}
