package com.fiskmods.heroes.common.spell;

import java.util.ArrayList;
import java.util.List;

/**
 * Sequência de teclas (WASD) que lança um feitiço.
 * STUB(port): o Sequencer e o acesso às KeyMappings do cliente entram com as teclas de poder (interaction/key).
 */
public class KeySequence {
   public final KeySequence.Key[] keys;

   public KeySequence(String sequence) {
      if (sequence == null || sequence.isEmpty()) {
         this.keys = new KeySequence.Key[0];
      } else {
         List<KeySequence.Key> list = new ArrayList<>();

         for (int i = 0; i < sequence.length(); i++) {
            KeySequence.Key key = KeySequence.Key.parse(sequence.charAt(i));
            if (key != null) {
               list.add(key);
            }
         }

         this.keys = list.toArray(new KeySequence.Key[0]);
      }
   }

   public static enum Key {
      W,
      A,
      S,
      D;

      private static KeySequence.Key parse(int c) {
         switch (c) {
            case 'a':
               return A;
            case 'd':
               return D;
            case 's':
               return S;
            case 'w':
               return W;
            default:
               return null;
         }
      }
   }
}
