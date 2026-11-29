package com.fiskmods.heroes.common.damage.property;

import com.fiskmods.heroes.client.pack.json.JsonType;
import com.fiskmods.heroes.client.pack.json.NBTType;

public class DamagePropertyReduceKnockback extends DamageProperty<Float> {
   public DamagePropertyReduceKnockback() {
      super(JsonType.FLOAT, NBTType.FLOAT);
   }

   // STUB(port): comportamento ainda não portado: pre, post
}
