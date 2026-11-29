package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.data.DataRequest;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import net.neoforged.fml.LogicalSide;
import net.minecraft.world.entity.player.Player;

public class KeyPressTransform extends KeyPressBase {
   public KeyPressTransform() {
      this.requireModifier(Modifier.TRANSFORMATION);
   }

   @Override
   public int getKey(Player player, Hero hero) {
      return KeyIndex.NONE;
   }

   @Override
   public boolean clientRequirements(Player player, Hero hero, InteractionInfo info) {
      return hero.getEnabledModifiers(player, Modifier.TRANSFORMATION, PowerProperty.IS_TOGGLE.isValue(true))
         .anyMatch(t -> KeyIndex.isDown(hero.getKey(player, t.get(PowerProperty.KEY))));
   }

   @Override
   public void receive(Player sender, Player clientPlayer, InteractionInfo info, LogicalSide side) {
      if (side.isClient()) {
         Hero hero = HeroTracker.get(sender);
         if (hero != null) {
            hero.getEnabledModifiers(sender, Modifier.TRANSFORMATION, PowerProperty.IS_TOGGLE.isValue(true)).forEach(e -> {
               if (e != null && KeyIndex.isDown(hero.getKey(sender, e.get(PowerProperty.KEY)))) {
                  DataRequest<Boolean> data = e.get(PowerProperty.TRANSFORMATION).toggle;
                  if (data.hasResult()) {
                     boolean flag = !data.get().get(sender);
                     if (data.get().set(sender, flag).success()) {
                        e.broadcastSoundAtEntity(sender, flag ? SoundTrigger.ENABLE : SoundTrigger.DISABLE);
                        data.get().sync(sender);
                     }
                  }
               }
            });
         }
      }
   }
}
