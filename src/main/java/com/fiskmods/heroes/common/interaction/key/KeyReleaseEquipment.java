package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.equipment.EquipmentType;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.modifier.ModifierEquipment;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import com.fiskmods.heroes.common.interaction.Interaction.TargetPoint;
import net.neoforged.fml.LogicalSide;
import net.minecraft.world.entity.player.Player;

public class KeyReleaseEquipment extends KeyReleaseBase {
   public KeyReleaseEquipment() {
      this.requireModifier(Modifier.EQUIPMENT);
   }

   @Override
   public boolean clientRequirements(Player player, Hero hero, InteractionInfo info) {
      boolean flag = !ModifierEquipment.beltChanged && super.clientRequirements(player, hero, info);
      ModifierEquipment.beltChanged = false;
      return flag;
   }

   @Override
   public int getKey(Player player, Hero hero) {
      return hero.getKey(player, "UTILITY_BELT");
   }

   @Override
   public void receive(Player sender, Player clientPlayer, InteractionInfo info, LogicalSide side) {
      byte b = Vars.UTILITY_BELT_TYPE.get(sender);
      Vars.PREV_UTILITY_BELT_TYPE.clamp(sender, (byte)0, (byte)EquipmentType.REGISTRY.getKeys().size());
      if (b < 0) {
         Vars.UTILITY_BELT_TYPE.set(sender, Vars.PREV_UTILITY_BELT_TYPE.get(sender));
      } else {
         Vars.PREV_UTILITY_BELT_TYPE.set(sender, b);
         Vars.UTILITY_BELT_TYPE.set(sender, (byte)-1);
      }

      if (side.isClient() && sender == clientPlayer) {
         Hero hero = HeroTracker.get(sender);
         ModifierEntry e;
         if (hero != null && (e = hero.getEnabledModifier(sender, Modifier.EQUIPMENT)) != null) {
            e.dispatchSoundAtEntity(sender, SoundTrigger.SWITCH);
            e.get(PowerProperty.EQUIPMENT).getActive(sender).dispatchSoundAtEntity(sender, SoundTrigger.SWITCH);
         }
      }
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
