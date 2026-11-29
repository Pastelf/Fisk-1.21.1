package com.fiskmods.heroes.client.keybinds;

import com.fiskmods.heroes.common.config.SHConfig;
import com.mojang.blaze3d.platform.InputConstants;

public class KeyBindingHero extends SHKeyBinding {
   public KeyBindingHero(String name, int index, SHConfig.KeySetup defaultSetup) {
      super(name, index + 1, toKey(defaultSetup, index + 1).getValue());
   }

   /** Era load(KeySetup): quem ainda está na tecla padrão do esquema antigo passa para a do novo. */
   public void load(SHConfig.KeySetup previous, SHConfig.KeySetup setup) {
      if (this.getKey().equals(toKey(previous, this.keyIndex))) {
         this.setKey(toKey(setup, this.keyIndex));
      }
   }

   /**
    * Port: a tecla padrão vem do esquema da configuração (era getKeyCodeDefault). Na 1.21 o campo defaultKey do
    * KeyMapping é final; por isso getDefaultKey e isDefault são sobrescritos.
    */
   @Override
   public InputConstants.Key getDefaultKey() {
      return toKey(SHKeyBinds.currentSetup(), this.keyIndex);
   }

   @Override
   public boolean isDefault() {
      return this.getKey().equals(this.getDefaultKey()) && this.getKeyModifier() == this.getDefaultKeyModifier();
   }

   /** Port: os esquemas guardavam códigos LWJGL2; aqui guardam letras, que viram teclas GLFW. */
   static InputConstants.Key toKey(SHConfig.KeySetup setup, int keyIndex) {
      return InputConstants.getKey("key.keyboard." + setup.keys.get(keyIndex - 2).toLowerCase());
   }
}
