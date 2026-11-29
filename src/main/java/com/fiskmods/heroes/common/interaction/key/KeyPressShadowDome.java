package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import com.fiskmods.heroes.common.interaction.Interaction.TargetPoint;
import net.neoforged.fml.LogicalSide;
import net.minecraft.world.entity.player.Player;

public class KeyPressShadowDome extends KeyPressBase {
   public KeyPressShadowDome() {
      this.requireModifier(Modifier.SHADOWDOME);
   }

   @Override
   public boolean serverRequirements(Player player, Hero hero, InteractionInfo info) {
      return Vars.LIGHTSOUT_ID.get(player) > -1;
   }

   @Override
   public int getKey(Player player, Hero hero) {
      return hero.getKey(player, "SHADOWDOME");
   }

   @Override
   public void receive(Player sender, Player clientPlayer, InteractionInfo info, LogicalSide side) {
      // STUB(port): comportamento ainda não portado: depende de entidades/efeitos da Fase 4.
   }

   @Override
   public boolean syncWithServer() {
      return true;
   }

   @Override
   public TargetPoint getTargetPoint(Player player, InteractionInfo info) {
      return TARGET_NONE;
   }
}
