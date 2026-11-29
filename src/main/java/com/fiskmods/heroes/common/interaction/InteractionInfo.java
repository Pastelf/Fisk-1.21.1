package com.fiskmods.heroes.common.interaction;

import net.minecraft.network.FriendlyByteBuf;

public class InteractionInfo {
   public final InteractionType type;
   public final int x;
   public final int y;
   public final int z;
   public final int side;
   public final int pressTime;
   public final int pressIndex;

   public InteractionInfo(InteractionType type, int x, int y, int z, int side, int pressTime, int pressIndex) {
      this.type = type;
      this.x = x;
      this.y = y;
      this.z = z;
      this.side = side;
      this.pressTime = pressTime;
      this.pressIndex = pressIndex;
   }

   public InteractionInfo(FriendlyByteBuf buf) {
      this.type = InteractionType.values()[Math.abs(buf.readByte() & 255) % InteractionType.values().length];
      if (this.type != InteractionType.LEFT_CLICK_BLOCK && this.type != InteractionType.RIGHT_CLICK_BLOCK) {
         this.x = 0;
         this.y = 0;
         this.z = 0;
         this.side = 0;
      } else {
         this.x = buf.readInt();
         this.y = buf.readInt();
         this.z = buf.readInt();
         this.side = buf.readByte();
      }

      if (this.type == InteractionType.KEY_RELEASE) {
         this.pressTime = buf.readShort();
         this.pressIndex = buf.readByte();
      } else {
         this.pressTime = 0;
         this.pressIndex = 0;
      }
   }

   public void toBytes(FriendlyByteBuf buf) {
      buf.writeByte(this.type.ordinal());
      if (this.type == InteractionType.LEFT_CLICK_BLOCK || this.type == InteractionType.RIGHT_CLICK_BLOCK) {
         buf.writeInt(this.x);
         buf.writeInt(this.y);
         buf.writeInt(this.z);
         buf.writeByte(this.side);
      } else if (this.type == InteractionType.KEY_RELEASE) {
         buf.writeShort(this.pressTime);
         buf.writeByte(this.pressIndex);
      }
   }
}
