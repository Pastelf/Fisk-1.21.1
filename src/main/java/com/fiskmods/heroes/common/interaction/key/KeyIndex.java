package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.FiskHeroes;

/**
 * Port: no original as interações devolviam a KeyBinding do cliente (getKey anotado com @SideOnly). Na 1.21 a
 * KeyMapping só existe no cliente físico, e referenciá-la em classes comuns quebra o servidor dedicado; então o
 * código comum passa a falar em índices, e só o cliente (SHKeyBinds) sabe qual KeyMapping é cada um.
 * Os índices são os do SHKeyBinds.KEY_MAPPINGS original.
 */
public final class KeyIndex {
   public static final int NONE = -1;
   /** O botão de ataque do vanilla (heróis com addKeyBind(..., -1)). */
   public static final int ATTACK = -2;
   /** O botão de usar item do vanilla (o bloqueio do escudo: keyBindUseItem no original). */
   public static final int USE = -3;
   /** A tecla de correr do vanilla (keyBindSprint no original: o voo com impulso). */
   public static final int SPRINT = -4;
   public static final int MASK = 0;
   public static final int WEAPON = 1;
   public static final int ABILITY_1 = 2;
   public static final int ABILITY_2 = 3;
   public static final int ABILITY_3 = 4;
   public static final int ABILITY_4 = 5;
   public static final int ABILITY_5 = 6;
   public static final int COUNT = 7;

   private KeyIndex() {
   }

   /**
    * O número que o script passa em hero.addKeyBind (1 a 5, ou -1 para o ataque) → índice. Era o SHKeyBinds.get, que
    * aceitava i até KEY_MAPPINGS.length - 1 e lia KEY_MAPPINGS[i + 1], estourando o array com 6; aqui o limite é 5.
    */
   public static int fromHeroKey(int key) {
      if (key == -1) {
         return ATTACK;
      }
      return key >= 1 && key < COUNT - 1 ? key + 1 : NONE;
   }

   public static boolean isDown(int index) {
      return index != NONE && FiskHeroes.proxy.isKeyDown(index);
   }
}
