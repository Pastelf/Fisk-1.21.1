package com.fiskmods.heroes.client.pack.json.sound;

import io.netty.buffer.ByteBuf;

public interface IDispatchContext {
   DispatchContextType getContextType();

   Object createContext();

   void serializeContext(ByteBuf var1);
}
