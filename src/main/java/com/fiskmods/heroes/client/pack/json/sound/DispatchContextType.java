package com.fiskmods.heroes.client.pack.json.sound;

import io.netty.buffer.ByteBuf;
import java.util.function.Function;
import net.minecraft.world.level.Level;

public enum DispatchContextType {
   NONE(null),
   ENTITY(EntityContext::fromBytes),
   // STUB(port): ControlPoint é do FiskTag; a constante fica para manter os ordinais
   CONTROL_POINT(buf -> {
      throw new UnsupportedOperationException("FiskTag fora do escopo do port");
   });

   private final Function<ByteBuf, Function<Level, ?>> func;

   private DispatchContextType(Function<ByteBuf, Function<Level, ?>> f) {
      this.func = f;
   }

   public Function<Level, ?> fromBytes(ByteBuf buf) {
      return this.func.apply(buf);
   }
}
