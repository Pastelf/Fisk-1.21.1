package com.fiskmods.heroes.client.pack.json.sound;

import com.fiskmods.heroes.pack.accessor.entity.JSEntity;
import io.netty.buffer.ByteBuf;
import java.util.function.Function;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

public class EntityContext implements IDispatchContext {
   public final Entity entity;

   public EntityContext(Entity entity) {
      this.entity = entity;
   }

   @Override
   public DispatchContextType getContextType() {
      return DispatchContextType.ENTITY;
   }

   @Override
   public Object createContext() {
      return JSEntity.wrap(this.entity);
   }

   @Override
   public void serializeContext(ByteBuf buf) {
      buf.writeInt(this.entity.getId());
   }

   public static Function<Level, ?> fromBytes(ByteBuf buf) {
      int id = buf.readInt();
      return world -> JSEntity.wrap(world.getEntity(id));
   }
}
