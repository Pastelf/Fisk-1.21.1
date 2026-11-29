package com.fiskmods.heroes.client.pack.json.sound;

import io.netty.buffer.ByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

public interface IDispatchTarget<T extends IDispatchTarget<T>> {
   SoundDispatcher getDispatcher();

   DispatchTargetFormat getFormat();

   void dispatchToBytes(ByteBuf var1);

   default SoundDispatchData dispatchData(SoundTrigger trigger) {
      return new SoundDispatchData(true, trigger, this);
   }

   default SoundDispatcher getDispatcherSafe(SoundTrigger trigger) {
      SoundDispatcher dispatcher = this.getDispatcher();
      if (dispatcher == null) {
         throw new UnsupportedOperationException(String.format("Unable to dispatch sound event %s for %s %s", trigger, this.getClass().getSimpleName(), this));
      } else {
         return dispatcher;
      }
   }

   default void dispatchSoundAtEntity(Entity entity, SoundTrigger trigger) {
      this.getDispatcherSafe(trigger).dispatchAtEntity(entity, trigger, this, true);
   }

   default void dispatchSoundAt(Level world, double x, double y, double z, SoundTrigger trigger) {
      this.getDispatcherSafe(trigger).dispatchAt(world, x, y, z, trigger, this);
   }

   default void broadcastSoundAtEntity(Entity entity, SoundTrigger trigger) {
      this.getDispatcherSafe(trigger).broadcastAtEntity(entity, trigger, this);
   }
}
