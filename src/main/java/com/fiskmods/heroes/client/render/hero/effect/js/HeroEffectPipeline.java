package com.fiskmods.heroes.client.render.hero.effect.js;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * As filas de efeitos de quem está sendo desenhado: o render() do script de cada peça põe os efeitos na fila da peça,
 * e a HeroEffectLayer desenha as filas depois do traje.
 * Port: a pilha é aberta e fechada pelo RenderPlayerEvent (no original, pelo RenderPlayer e pelo braço em 1ª pessoa).
 * Fora dela (um mob vestido, por exemplo), os efeitos não entram em fila nenhuma. O ArrayStack virou um ArrayDeque, e
 * o initialize (que chamava o preRender) não é mais preciso: o HumanoidArmorLayer já chama.
 */
public enum HeroEffectPipeline {
   INSTANCE;

   private final Deque<State> states = new ArrayDeque<>();

   public static State push() {
      State state = new State();
      INSTANCE.states.push(state);
      return state;
   }

   public static void pop() {
      State state = INSTANCE.states.poll();
      if (state != null) {
         state.clear();
      }
   }

   public static State get() {
      return INSTANCE.states.peek();
   }

   public static boolean isEmpty() {
      return INSTANCE.states.isEmpty();
   }

   public static class State {
      @SuppressWarnings("unchecked")
      private final List<HeroEffectRenderer>[] effectQueue = new List[4];
      private final List<HeroEffectRenderer> effectQueueLast = new ArrayList<>();
      public int lastSlot = -1;

      private State() {
         for (int i = 0; i < this.effectQueue.length; i++) {
            this.effectQueue[i] = new ArrayList<>();
         }
      }

      public void clear() {
         for (List<HeroEffectRenderer> list : this.effectQueue) {
            list.clear();
         }

         this.effectQueueLast.clear();
         this.lastSlot = -1;
      }

      public List<HeroEffectRenderer> get(int slot) {
         return this.effectQueue[slot];
      }

      public List<HeroEffectRenderer> getLast() {
         return this.effectQueueLast;
      }

      public void commit(HeroEffectRenderer effect, int slot, boolean last) {
         (last ? this.effectQueueLast : this.effectQueue[slot]).add(effect);
      }
   }
}
