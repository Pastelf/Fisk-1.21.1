package com.fiskmods.heroes.common.proxy;

import com.fiskmods.heroes.client.HeroRendererLoader;
import com.fiskmods.heroes.client.keybinds.SHKeyBinds;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.event.hero.ClientSuitHandler;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.util.Phase;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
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
   public void addPersistentEffect(LivingEntity entity, String effect) {
      com.fiskmods.heroes.client.render.effect.EffectRenderHandler.addPersistent(entity, com.fiskmods.heroes.client.render.effect.EffectBeam.valueOf(effect));
   }

   @Override
   public void spawnBeamParticles(LivingEntity entity, String effect, net.minecraft.world.phys.HitResult mop, float scale) {
      com.fiskmods.heroes.client.render.effect.EffectBeam.valueOf(effect).doParticles(entity, mop, scale);
   }

   @Override
   public boolean isKeyDown(int index) {
      if (!Minecraft.getInstance().isSameThread()) {
         return false;
      }
      KeyMapping key = SHKeyBinds.get(index);
      return key != null && key.isDown();
   }

   @Override
   public void tickSuitEntity(LivingEntity entity, HeroIteration iter, Phase phase) {
      super.tickSuitEntity(entity, iter, phase);
      if (entity.level().isClientSide) {
         ClientSuitHandler.tick(entity, iter, phase);
      }
   }

   @Override
   public void onHeroPacksLoaded() {
      Minecraft mc = Minecraft.getInstance();
      mc.execute(() -> HeroRendererLoader.load(mc.getResourceManager()));
   }

   @Override
   public ResourceLocation getArmorTexture(ItemStack stack, Entity entity, int slot) {
      HeroIteration iter = HeroTracker.getHeroIterFromArmor(stack);
      if (iter != null) {
         ResourceLocation texture = HeroRenderer.get(iter, entity).getTexture(stack, entity, slot);
         return HeroRendererLoader.textureExists(texture) ? texture : null;
      }

      return null;
   }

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
