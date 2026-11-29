package com.fiskmods.heroes.common.damage.property;

import com.fiskmods.heroes.client.pack.json.JsonType;
import com.fiskmods.heroes.client.pack.json.NBTType;

public class DamagePropertyCookEntity extends DamageProperty<Boolean> {
   public DamagePropertyCookEntity() {
      super(JsonType.BOOLEAN, NBTType.BOOLEAN);
   }

   // STUB(port): comportamento ainda não portado: pre, post
}
