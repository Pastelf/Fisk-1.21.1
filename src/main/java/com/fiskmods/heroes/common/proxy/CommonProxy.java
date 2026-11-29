package com.fiskmods.heroes.common.proxy;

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

   /** Era SHClientUtils.reloadRenderers: refaz a malha dos chunks (intangibilidade e forma de sombra mudam o que se vê). */
   public void reloadRenderers() {
   }

   public float getRenderTick() {
      return 1.0F;
   }

   public CommonProxy.IMovementInput getMovementInput() {
      return CommonProxy.IMovementInput.NULL;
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
