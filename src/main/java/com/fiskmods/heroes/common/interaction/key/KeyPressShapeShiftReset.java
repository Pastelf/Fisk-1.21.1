package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import com.fiskmods.heroes.common.interaction.Interaction.TargetPoint;
import net.neoforged.fml.LogicalSide;
import net.minecraft.world.entity.player.Player;

public class KeyPressShapeShiftReset extends KeyPressBase {
   public static final String KEY = "SHAPE_SHIFT_RESET";

   public KeyPressShapeShiftReset() {
      this.requireModifier(Modifier.SHAPE_SHIFTING);
   }

   @Override
   public boolean serverRequirements(Player player, Hero hero, InteractionInfo info) {
      return Vars.DISGUISE.get(player) != null && Vars.SHAPE_SHIFT_TIMER.get(player) == 0.0F;
   }

   @Override
   public int getKey(Player player, Hero hero) {
      return hero.getKey(player, "SHAPE_SHIFT_RESET");
   }

   @Override
   public void receive(Player sender, Player clientPlayer, InteractionInfo info, LogicalSide side) {
      Vars.SHAPE_SHIFT_TIMER.set(sender, 1.0F);
      Vars.SHAPE_SHIFTING_FROM.set(sender, Vars.DISGUISE.get(sender));
      Vars.SHAPE_SHIFTING_TO.set(sender, null);
   }

   @Override
   public boolean syncWithServer() {
      return true;
   }

   @Override
   public TargetPoint getTargetPoint(Player player, InteractionInfo Info) {
      return TARGET_ALL;
   }
}
