package com.fiskmods.heroes.common.proxy;

import com.fiskmods.heroes.client.keybinds.SHKeyBinds;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/** Proxy do cliente. Só é carregada a partir do {@code FiskHeroesClient}. */
public class ClientProxy extends CommonProxy {
   @Override
   public Player getPlayer() {
      return Minecraft.getInstance().player;
   }

   @Override
   public boolean isClientPlayer(Entity entity) {
      return entity == this.getPlayer();
   }

   /**
    * Port: substitui o KeyBinding.getIsKeyPressed das interações. No singleplayer a proxy do cliente também é a do
    * servidor integrado, então fora da thread do cliente a resposta é false (o servidor não vê teclado).
    */
   @Override
   public boolean isKeyDown(int index) {
      if (!Minecraft.getInstance().isSameThread()) {
         return false;
      }
      KeyMapping key = SHKeyBinds.get(index);
      return key != null && key.isDown();
   }

   // STUB(port): tickSuitEntity do cliente também chamava ClientSuitHandler.tick (efeitos de render, rastro, capa),
   // que volta com a renderização na Fase 5.

   @Override
   public void reloadRenderers() {
      Minecraft.getInstance().levelRenderer.allChanged();
   }

   @Override
   public CommonProxy.IMovementInput getMovementInput() {
      return new CommonProxy.IMovementInput() {
         @Override
         public float forward() {
            return Minecraft.getInstance().player != null ? Minecraft.getInstance().player.input.forwardImpulse : 0.0F;
         }

         @Override
         public float strafe() {
            return Minecraft.getInstance().player != null ? Minecraft.getInstance().player.input.leftImpulse : 0.0F;
         }

         @Override
         public boolean jump() {
            return Minecraft.getInstance().player != null && Minecraft.getInstance().player.input.jumping;
         }

         @Override
         public boolean sneak() {
            return Minecraft.getInstance().player != null && Minecraft.getInstance().player.input.shiftKeyDown;
         }
      };
   }

   /** Port: era ClientRenderHandler.renderTick; o DeltaTracker da 1.21 já dá o partial tick. */
   @Override
   public float getRenderTick() {
      return Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
   }
}
