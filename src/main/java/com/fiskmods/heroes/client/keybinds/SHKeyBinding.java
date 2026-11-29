package com.fiskmods.heroes.client.keybinds;

import com.fiskmods.heroes.common.event.ClientInputHandler;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;

public class SHKeyBinding extends KeyMapping {
   /** Port: a categoria era o texto literal "Fisk's Superheroes"; na 1.21 é uma chave de tradução. */
   public static final String CATEGORY = "key.categories.fiskheroes";
   public final int keyIndex;
   public String suitKeyDescription;
   public String keyValue = "";

   public SHKeyBinding(String name, int index, int key) {
      super(name, InputConstants.Type.KEYSYM, key, CATEGORY);
      this.suitKeyDescription = name;
      this.keyIndex = index;
      SHKeyBinds.KEY_MAPPINGS[index] = this;
   }

   public boolean needsMoreInput() {
      return this.hasScroll() || this.hasLeftClick() || this.hasRightClick();
   }

   public boolean hasScroll() {
      return this.keyValue.equals("SUPER_SPEED")
         || this.keyValue.equals("UTILITY_BELT")
         || this.keyValue.equals("SIZE_MANIPULATION")
         || this.keyValue.equals("GRAVITY_MANIPULATION")
         || this.keyValue.equals("QUIVER_CYCLE");
   }

   public boolean hasLeftClick() {
      return this.keyValue.equals("SHIELD_THROW");
   }

   public boolean hasRightClick() {
      return this.keyValue.equals("EARTHQUAKE") || this.keyValue.equals("GROUND_SMASH");
   }

   /** Era getIsKeyPressed. */
   @Override
   public boolean isDown() {
      return super.isDown() && !ClientInputHandler.blockKeyPresses;
   }

   /** Era isPressed: com as teclas bloqueadas o clique é consumido e descartado. */
   @Override
   public boolean consumeClick() {
      if (ClientInputHandler.blockKeyPresses) {
         super.consumeClick();
         return false;
      } else {
         return super.consumeClick();
      }
   }

   @Override
   public String toString() {
      return this.getName();
   }
}
