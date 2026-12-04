package com.fiskmods.heroes.common.proxy;

import net.minecraft.world.entity.LivingEntity;
import com.fiskmods.heroes.util.Phase;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.event.hero.SuitMovementHandler;
import com.fiskmods.heroes.common.event.hero.CommonSuitHandler;
import com.fiskmods.heroes.common.interaction.InteractionHandler;
import com.fiskmods.heroes.client.animation.AnimationState;
import com.fiskmods.heroes.client.pack.json.sound.SoundDispatcher;
import com.fiskmods.heroes.common.DimensionalCoords;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.data.type.CooldownContainer;
import com.fiskmods.heroes.common.data.type.WallCrawling;
import com.fiskmods.heroes.common.quiver.Quiver;
import com.fiskmods.heroes.util.SaveHelper;
import io.netty.buffer.ByteBuf;
import java.util.Map;
import java.util.Set;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/**
 * Proxy comum. Na 1.21 o lado cliente troca a instância em {@code FiskHeroesClient}.
 * STUB(port): só o que o núcleo já usa (jogador do cliente, render tick e adaptadores do SaveHelper).
 */
public class CommonProxy {
   private final SuitMovementHandler[] movementHandler = new SuitMovementHandler[2];

   /** Ordem do original: regras, DataVars, modifiers, efeitos de status; depois os adaptadores. */
   public void preInit() {
      Rule.init();
      DataVar.init();
      Modifier.register();
      StatEffect.register();
      InteractionHandler.register();
      this.registerAdapters();
   }

   public void registerAdapters() {
      SaveHelper.registerAdapter(AnimationState.class, new AnimationState.Adapter());
      SaveHelper.registerAdapter(CooldownContainer.class, new CooldownContainer.Adapter());
      SaveHelper.registerAdapter(WallCrawling.class, new WallCrawling.Adapter());
      SaveHelper.registerAdapter(
         DimensionalCoords.class, SaveHelper.ISaveAdapter.<DimensionalCoords>create(SaveHelper.ISaveAdapter.asCompound(DimensionalCoords::new), (ByteBuf t) -> new DimensionalCoords(t))
      );
      // STUB(port): adaptador de Hero (por nome) volta com o Hero completo (camada 5)
      SaveHelper.registerAdapter(Quiver.class, SaveHelper.ISaveAdapter.create(SaveHelper.ISaveAdapter.asLong(Quiver::new), t -> new Quiver(t.readLong())));
   }

   public SoundDispatcher createSoundDispatcher(Map<String, Set<String>> map) {
      return new SoundDispatcher().load(map);
   }

   public Player getPlayer() {
      return null;
   }

   public boolean isClientPlayer(Entity entity) {
      return false;
   }

   /** Se a tecla de índice {@code KeyIndex} está apertada. Só o cliente sabe; aqui é sempre false. */
   public boolean isKeyDown(int index) {
      return false;
   }

   /**
    * Port: era o EffectRenderHandler.addPersistent chamado direto pelos modifiers (com @SideOnly). O efeito é o nome de
    * um EffectBeam (HEAT_VISION, ENERGY_PROJ, CHARGED_BEAM...). Só o cliente desenha; aqui não faz nada.
    */
   public void addPersistentEffect(net.minecraft.world.entity.LivingEntity entity, String effect) {
   }

   /** As partículas no ponto de impacto de um raio contínuo (o efeito é o nome do EffectBeam). Só o cliente solta. */
   public void spawnBeamParticles(LivingEntity entity, String effect, net.minecraft.world.phys.HitResult mop, float scale) {
   }

   /** Era SHClientUtils.reloadRenderers: refaz a malha dos chunks (intangibilidade e forma de sombra mudam o que se vê). */
   public void reloadRenderers() {
   }

   public float getRenderTick() {
      return 1.0F;
   }

   public void tickSuitEntity(LivingEntity entity, HeroIteration iter, Phase phase) {
      CommonSuitHandler.tick(entity, iter, phase);
      if (phase == Phase.END) {
         this.getMovementHandler(entity.level().isClientSide).tick(entity);
      }
   }

   public SuitMovementHandler getMovementHandler(boolean isRemote) {
      int i = isRemote ? 1 : 0;
      if (this.movementHandler[i] == null) {
         this.movementHandler[i] = new SuitMovementHandler();
      }

      return this.movementHandler[i];
   }

   public CommonProxy.IMovementInput getMovementInput() {
      return CommonProxy.IMovementInput.NULL;
   }

   /** Depois de carregar os heropacks. No cliente, lê os renderers dos trajes. */
   public void onHeroPacksLoaded() {
   }

   /**
    * A textura do traje para a peça {@code slot} (0 = capacete ... 3 = botas), ou null para a textura do material.
    * Port: era o ItemHeroArmor.getArmorTexture, que no 1.7.10 já ficava no item; aqui o render é só do cliente.
    */
   public net.minecraft.resources.ResourceLocation getArmorTexture(net.minecraft.world.item.ItemStack stack, Entity entity, int slot) {
      return null;
   }

   public interface IMovementInput {
      CommonProxy.IMovementInput NULL = new CommonProxy.IMovementInput() {
      };

      default float forward() {
         return 0.0F;
      }

      default float strafe() {
         return 0.0F;
      }

      default boolean jump() {
         return false;
      }

      default boolean sneak() {
         return false;
      }
   }
}
