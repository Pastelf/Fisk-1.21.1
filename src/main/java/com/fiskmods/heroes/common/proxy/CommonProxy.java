package com.fiskmods.heroes.common.proxy;

import com.fiskmods.heroes.client.animation.AnimationState;
import com.fiskmods.heroes.common.DimensionalCoords;
import com.fiskmods.heroes.common.data.type.CooldownContainer;
import com.fiskmods.heroes.common.data.type.WallCrawling;
import com.fiskmods.heroes.common.quiver.Quiver;
import com.fiskmods.heroes.util.SaveHelper;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/**
 * Proxy comum. Na 1.21 o lado cliente troca a instância em {@code FiskHeroesClient}.
 * STUB(port): só o que o núcleo já usa (jogador do cliente, render tick e adaptadores do SaveHelper).
 */
public class CommonProxy {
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

   public Player getPlayer() {
      return null;
   }

   public boolean isClientPlayer(Entity entity) {
      return false;
   }

   public float getRenderTick() {
      return 1.0F;
   }
}
