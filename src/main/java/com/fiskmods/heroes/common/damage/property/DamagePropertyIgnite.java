package com.fiskmods.heroes.common.damage.property;

import com.fiskmods.heroes.client.pack.json.JsonType;
import com.fiskmods.heroes.client.pack.json.NBTType;

public class DamagePropertyIgnite extends DamageProperty<Integer> {
   public DamagePropertyIgnite() {
      super(JsonType.INTEGER, NBTType.INTEGER);
   }

   @Override
   public int priority() {
      return 1;
   }

   // STUB(port): comportamento ainda não portado: post
}
