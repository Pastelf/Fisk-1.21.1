package com.fiskmods.heroes.client.animation;

import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.util.SaveHelper;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.Entity;

/**
 * Pilha de animações do jogador (Vars.PLAYER_ANIMATION).
 * STUB(port): sem entradas por enquanto; Animation/AnimationEntry entram com as animações na Fase 5.
 * O formato na rede (um byte com a quantidade de entradas) já é o do original.
 */
public class AnimationState implements SaveHelper.ISerializableObject<AnimationState> {
   public void update(Entity entity) {
   }

   public boolean isEmpty() {
      return true;
   }

   @Override
   public Tag writeToNBT() {
      return new CompoundTag();
   }

   @Override
   public void toBytes(ByteBuf buf) {
      buf.writeByte(0);
   }

   public static DataVar.IDataFactory<AnimationState> factory() {
      return DataVar.IDataFactory.create(AnimationState::new, false);
   }

   public static class Adapter implements SaveHelper.ISaveAdapter<AnimationState> {
      @Override
      public AnimationState readFromNBT(Tag tag) {
         return new AnimationState();
      }

      @Override
      public AnimationState fromBytes(ByteBuf buf) {
         int i = buf.readByte() & 255;
         if (i != 0) {
            throw new IllegalStateException("AnimationState com entradas ainda não é suportado no port");
         }
         return new AnimationState();
      }
   }
}
