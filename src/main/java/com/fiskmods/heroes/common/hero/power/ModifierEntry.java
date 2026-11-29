package com.fiskmods.heroes.common.hero.power;

import com.fiskmods.heroes.client.pack.json.sound.DispatchTargetFormat;
import com.fiskmods.heroes.client.pack.json.sound.IDispatchTarget;
import com.fiskmods.heroes.client.pack.json.sound.SoundDispatcher;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import net.minecraft.network.Utf8String;
import io.netty.buffer.ByteBuf;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.nbt.CompoundTag;

public class ModifierEntry implements IDispatchTarget<ModifierEntry> {
   public final Modifier modifier;
   public final String id;
   private final Map<PowerProperty, PropertyGetter> properties = new HashMap<>();
   private Power power;
   private int index;

   public ModifierEntry(Modifier modifier, String id, Map<PowerProperty, Object> props) {
      this.modifier = modifier;
      this.id = id;
      Map<PowerProperty, Object> map = new HashMap<>(modifier.getProperties());
      map.putAll(props);

      for (Entry<PowerProperty, Object> e : map.entrySet()) {
         if (e.getValue() == null) {
            throw new IllegalStateException(String.format("Missing required field '%s' for Modifier '%s'", e.getKey().name, modifier.getName()));
         }

         PathJoiner key = new PathJoiner('.');
         this.properties.put(e.getKey(), e.getKey().createGetter(this, key.add(modifier.getName()).add(e.getKey().name), e.getValue()));
      }

      modifier.init(this);
   }

   void init(Power power, int index) {
      this.power = power;
      this.index = index;
   }

   public void toBytes(ByteBuf buf) {
      Utf8String.write(buf, this.power.getName(), 32767);
      buf.writeShort(this.getIndex());
   }

   public CompoundTag writeToNBT(CompoundTag nbt) {
      nbt.putString("Power", this.power.getName());
      nbt.putShort("Index", (short)this.index);
      return nbt;
   }

   public static ModifierEntry fromBytes(ByteBuf buf) {
      Power power = PowerRegistry.get(Utf8String.read(buf, 32767));
      int i = buf.readShort() & '\uffff';
      return power != null ? power.get(i) : null;
   }

   public static ModifierEntry readFromNBT(CompoundTag nbt) {
      Power power = PowerRegistry.get(nbt.getString("Power"));
      return power != null ? power.get(nbt.getShort("Index") & '\uffff') : null;
   }

   public <T> T get(PowerProperty<T> property) {
      return (T)this.properties.get(property).get();
   }

   public Power getPower() {
      return this.power;
   }

   public int getIndex() {
      return this.index;
   }

   @Override
   public SoundDispatcher getDispatcher() {
      return this.get(PowerProperty.SOUND_EVENTS);
   }

   @Override
   public DispatchTargetFormat getFormat() {
      return DispatchTargetFormat.MODIFIER;
   }

   @Override
   public void dispatchToBytes(ByteBuf buf) {
      this.toBytes(buf);
   }

   @Override
   public String toString() {
      return "ModifierEntry [modifier=" + this.modifier + ", id=" + this.id + ", properties=" + this.properties + ", power=" + this.power + "]";
   }
}
