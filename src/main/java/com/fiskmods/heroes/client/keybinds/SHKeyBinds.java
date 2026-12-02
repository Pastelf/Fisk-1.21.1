package com.fiskmods.heroes.client.keybinds;

import com.fiskmods.heroes.common.config.SHConfig;
import com.fiskmods.heroes.common.interaction.key.KeyIndex;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import org.lwjgl.glfw.GLFW;

public class SHKeyBinds {
   public static final SHKeyBinding[] KEY_MAPPINGS = new SHKeyBinding[KeyIndex.COUNT];
   // Port: os códigos LWJGL2 54 (RShift) e 56 (LAlt) viraram as constantes GLFW equivalentes.
   public static final SHKeyBinding MASK = new SHKeyBinding("key.openMask", KeyIndex.MASK, GLFW.GLFW_KEY_RIGHT_SHIFT);
   public static final SHKeyBinding WEAPON = new SHKeyBinding("key.equipItem", KeyIndex.WEAPON, GLFW.GLFW_KEY_LEFT_ALT);
   public static final KeyBindingHero ABILITY_1 = new KeyBindingHero("key.suitAbility1", 1, SHConfig.KeySetup.CVBFG);
   public static final KeyBindingHero ABILITY_2 = new KeyBindingHero("key.suitAbility2", 2, SHConfig.KeySetup.CVBFG);
   public static final KeyBindingHero ABILITY_3 = new KeyBindingHero("key.suitAbility3", 3, SHConfig.KeySetup.CVBFG);
   public static final KeyBindingHero ABILITY_4 = new KeyBindingHero("key.suitAbility4", 4, SHConfig.KeySetup.CVBFG);
   public static final KeyBindingHero ABILITY_5 = new KeyBindingHero("key.suitAbility5", 5, SHConfig.KeySetup.CVBFG);
   private static SHConfig.KeySetup loadedSetup = SHConfig.KeySetup.CVBFG;

   public static void register(RegisterKeyMappingsEvent event) {
      for (SHKeyBinding key : KEY_MAPPINGS) {
         event.register(key);
      }
   }

   /** Índice de {@link KeyIndex} → KeyMapping (o ataque é a do vanilla). Era o get(int), que recebia o número do herói. */
   public static KeyMapping get(int index) {
      if (index == KeyIndex.ATTACK) {
         return Minecraft.getInstance().options.keyAttack;
      } else if (index == KeyIndex.USE) {
         return Minecraft.getInstance().options.keyUse;
      } else if (index == KeyIndex.SPRINT) {
         return Minecraft.getInstance().options.keySprint;
      }
      return index >= 0 && index < KEY_MAPPINGS.length ? KEY_MAPPINGS[index] : null;
   }

   public static SHConfig.KeySetup currentSetup() {
      return SHConfig.CLIENT_SPEC.isLoaded() ? SHConfig.CLIENT.keySetup.get() : SHConfig.KeySetup.CVBFG;
   }

   /** Era o trecho de SHClientConfig.load que aplicava o esquema de teclas; chamado quando a config carrega ou muda. */
   public static void onConfigLoad() {
      SHConfig.KeySetup setup = currentSetup();
      if (setup != loadedSetup) {
         for (SHKeyBinding key : KEY_MAPPINGS) {
            if (key instanceof KeyBindingHero hero) {
               hero.load(loadedSetup, setup);
            }
         }
         loadedSetup = setup;
         KeyMapping.resetMapping();
      }
   }
}
