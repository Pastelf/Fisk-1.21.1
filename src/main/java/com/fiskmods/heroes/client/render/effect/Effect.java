package com.fiskmods.heroes.client.render.effect;

import com.fiskmods.heroes.FiskHeroes;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.LivingEntity;

/**
 * Um efeito desenhado no mundo, preso a uma entidade (os feixes, o campo de força, os tentáculos).
 * Port: o doRender recebe a PoseStack (já na posição da entidade) e o MultiBufferSource; o MC (Minecraft.getMinecraft)
 * saiu, nenhum efeito portado usa.
 */
public interface Effect {
   void doRender(Effect.Entry e, PoseStack pose, MultiBufferSource buffers, LivingEntity anchor, boolean isClientPlayer, boolean isFirstPerson, float partialTicks);

   default void onUpdate(Effect.Entry e, LivingEntity anchor) {
   }

   public static class Entry {
      public final Effect effect;
      public final int maxTime;
      public int time;
      private boolean delete;

      public Entry(int ticks, Effect e) {
         this.maxTime = ticks;
         this.effect = e;
      }

      boolean tick(LivingEntity anchor) {
         this.effect.onUpdate(this, anchor);
         return this.delete || ++this.time > this.maxTime && !this.isIndefinite();
      }

      public void markForDeletion() {
         this.delete = true;
      }

      public float progress() {
         return this.isIndefinite() ? 1.0F : ((float)this.time + FiskHeroes.proxy.getRenderTick()) / (float)this.maxTime;
      }

      public boolean isIndefinite() {
         return this.maxTime < 0;
      }
   }
}
