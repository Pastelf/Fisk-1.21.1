package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.common.data.type.CooldownContainer;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import com.fiskmods.heroes.common.interaction.Interaction.TargetPoint;
import net.neoforged.fml.LogicalSide;
import net.minecraft.world.entity.player.Player;

public class KeyPressWebZip extends KeyPressBase {
   public static final String KEY = "WEB_ZIP";

   public KeyPressWebZip() {
      this.requireModifier(Modifier.WEB_ZIP);
   }

   @Override
   public boolean serverRequirements(Player player, Hero hero, InteractionInfo info) {
      return player.getMainHandItem().isEmpty(); // Port: mão vazia era null
   }

   @Override
   public boolean clientRequirements(Player player, Hero hero, InteractionInfo info) {
      return CooldownContainer.Cooldown.WEB_ZIP.available(player) && super.clientRequirements(player, hero, info);
   }

   @Override
   public int getKey(Player player, Hero hero) {
      return hero.getKey(player, "WEB_ZIP");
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
