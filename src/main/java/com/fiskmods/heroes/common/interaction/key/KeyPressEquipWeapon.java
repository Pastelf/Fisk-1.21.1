package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.ItemHeroArmor;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.common.interaction.Interaction.TargetPoint;
import net.neoforged.fml.LogicalSide;
import java.util.Optional;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class KeyPressEquipWeapon extends KeyPressBase {
   @Override
   public boolean serverRequirements(Player player, Hero hero, InteractionInfo info) {
      return !player.isUsingItem() && !Vars.AIMING.get(player) && SHHelper.canEquipWeapon(player, hero);
   }

   public int getKey(Player player, Hero hero) {
      return KeyIndex.WEAPON;
   }

   @Override
   public void receive(Player sender, Player clientPlayer, InteractionInfo info, LogicalSide side) {
      Hero hero = HeroTracker.get(sender);
      ItemStack stack;
      if (hero != null && !hero.getWeaponStacks().isEmpty() && (stack = HeroTracker.getHeroCore(sender, hero)) != null) {
         if (hero.getWeaponStacks().size() == 1) {
            if (side.isServer()) {
               ItemStack weapon = Optional.ofNullable(ItemHeroArmor.getWeapons(stack)).map(t -> (ItemStack)t[0]).orElse(null);
               ItemStack held = sender.getMainHandItem();
               // Port: mão vazia era null; agora é ItemStack.EMPTY. setCurrentItemOrArmor(0, ...) era a mão principal.
               if (weapon != null && held.isEmpty()) {
                  ItemHeroArmor.setWeapons(stack, null);
                  sender.setItemInHand(InteractionHand.MAIN_HAND, weapon.copy());
                  hero.dispatchSoundAtEntity(sender, SoundTrigger.WEAPON_EQUIP);
               } else if (weapon == null && !held.isEmpty() && hero.isValidWeapon(held)) {
                  ItemHeroArmor.setWeapons(stack, new ItemStack[]{held});
                  hero.dispatchSoundAtEntity(sender, SoundTrigger.WEAPON_UNEQUIP);
                  sender.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
               }
            }
         } else if (side.isClient()) {
            this.openMenu(sender, hero);
         }
      }
   }

   private void openMenu(Player sender, Hero hero) {
      // STUB(port): comportamento ainda não portado: o GuiEquipmentMenu (heróis com mais de uma arma).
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
