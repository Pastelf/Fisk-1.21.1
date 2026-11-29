package com.fiskmods.heroes.client.keybinds;

import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.pack.HeroPackLoader;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.KeyMapping;
import net.minecraft.world.entity.player.Player;

public class KeyBindTranslator {
   public static void translate(Player player) {
      Hero hero = HeroTracker.get(player);

      for (SHKeyBinding key : SHKeyBinds.KEY_MAPPINGS) {
         key.suitKeyDescription = key.getName();
      }

      if (hero != null) {
         HeroPackLoader.loaded().ifPresent(() -> {
            Map<String, String> mappings = new HashMap<>();
            hero.translateKeys(mappings);

            for (Entry<String, String> e : mappings.entrySet()) {
               KeyMapping keybind = SHKeyBinds.get(hero.getKey(player, e.getKey()));
               if (keybind instanceof SHKeyBinding keyx) {
                  keyx.suitKeyDescription = e.getValue();
                  keyx.keyValue = e.getKey();
               }
            }
         });
      }
   }
}
