package com.fiskmods.heroes.pack.accessor.entity;

import net.minecraft.world.entity.player.Player;

/**
 * STUB(port): wrapper mínimo; os métodos que os scripts usam (ver a tabela "API de JS" no PORTING) entram depois do
 * carregamento dos heróis. Por enquanto só guarda o objeto embrulhado.
 */
public class JSPlayer extends JSEntityLiving {
   protected JSPlayer(Player player) {
      super(player);
   }

   public static JSPlayer wrapPlayer(Player player) {
      return player == null ? null : new JSPlayer(player);
   }

   public static JSPlayer wrap(Player player) {
      return wrapPlayer(player);
   }
}
