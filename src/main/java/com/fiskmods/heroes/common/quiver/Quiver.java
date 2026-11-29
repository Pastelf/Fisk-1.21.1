package com.fiskmods.heroes.common.quiver;

import com.fiskmods.heroes.util.SaveHelper;
import io.netty.buffer.ByteBuf;
import java.util.Objects;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.Tag;

/**
 * Aljava (flechas especiais), codificada num long.
 * STUB(port): só o código binário; tipos de flecha e inventário entram com as flechas na Fase 6.
 */
public class Quiver implements SaveHelper.ISerializableObject<Quiver> {
   private long code;

   public Quiver(long code) {
      this.code = code;
   }

   public long getBinaryCode() {
      return this.code;
   }

   public void setBinaryCode(long code) {
      this.code = code;
   }

   @Override
   public int hashCode() {
      return Long.hashCode(this.code);
   }

   @Override
   public boolean equals(Object obj) {
      return obj instanceof Quiver q && q.code == this.code;
   }

   @Override
   public String toString() {
      return "Quiver{" + Long.toBinaryString(this.code) + "}";
   }

   @Override
   public Tag writeToNBT() {
      return LongTag.valueOf(this.getBinaryCode());
   }

   @Override
   public void toBytes(ByteBuf buf) {
      buf.writeLong(this.getBinaryCode());
   }
}
