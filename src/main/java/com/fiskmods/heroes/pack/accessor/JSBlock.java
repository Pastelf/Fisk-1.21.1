package com.fiskmods.heroes.pack.accessor;

import com.fiskmods.heroes.mapper.Accessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

@Accessor
public class JSBlock {
   public static final JSBlock EMPTY = new JSBlock.Empty();
   private final Level world;
   private final Block block;
   // Port: na 1.21 o bloco vem de um BlockState, que também substitui a metadata.
   private final BlockState state;
   private final BlockPos pos;
   private final int x;
   private final int y;
   private final int z;

   private JSBlock(Level world, BlockState state, int x, int y, int z) {
      this.world = world;
      this.state = state;
      this.block = state != null ? state.getBlock() : null;
      this.pos = new BlockPos(x, y, z);
      this.x = x;
      this.y = y;
      this.z = z;
   }

   public static JSBlock wrap(Level world, int x, int y, int z) {
      if (world == null) {
         return EMPTY;
      } else {
         BlockState state = world.getBlockState(new BlockPos(x, y, z));
         return !state.isAir() ? new JSBlock(world, state, x, y, z) : EMPTY;
      }
   }

   @Accessor.ParamNames({"block"})
   @Accessor.Desc("Checks if this block is the same type and metadata as the specified block.")
   public boolean matches(JSBlock t) {
      return this.state == t.state; // Port: mesmo blockstate = mesmo tipo e "metadata"
   }

   @Accessor.Desc("Checks if this block doesn't exist or is an air block.")
   public boolean isEmpty() {
      return false;
   }

   @Accessor.Desc("Gets the registry name of this block.")
   public String name() {
      return BuiltInRegistries.BLOCK.getKey(this.block).toString();
   }

   @Accessor.Desc("Gets the metadata of this block.")
   public int metadata() {
      // Port: não há mais metadata na 1.21 (virou propriedades do blockstate); fica sempre 0.
      return 0;
   }

   @Accessor.Desc("Gets the hardness of this block, i.e. a value representing how long it takes to be mined.")
   public float hardness() {
      return this.state.getDestroySpeed(this.world, this.pos);
   }

   @Accessor.Desc("Checks if this block is solid, i.e. it can be collided with.")
   public boolean isSolid() {
      return !this.state.getCollisionShape(this.world, this.pos).isEmpty();
   }

   @Accessor.Desc("Gets this block in item form, as it would appear in an inventory.")
   public JSItem item() {
      return JSItem.wrap(new ItemStack(this.block));
   }

   @Accessor.Desc("Gets the item that this block will drop when mined.")
   public JSItem itemDropped() {
      // Port: os drops vêm da loot table; só o servidor consegue rolar. No cliente, o próprio bloco como item.
      if (this.world instanceof ServerLevel level) {
         return JSItem.wrap(Block.getDrops(this.state, level, this.pos, null).stream().findFirst().orElse(ItemStack.EMPTY));
      }
      return JSItem.wrap(new ItemStack(this.block));
   }

   @Override
   public String toString() {
      return this.name() + "@" + this.metadata();
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      } else {
         return obj instanceof String && this.name().equals(obj) ? true : this.toString().equals(String.valueOf(obj));
      }
   }

   private static class Empty extends JSBlock {
      public Empty() {
         super(null, null, 0, 0, 0);
      }

      @Override
      public boolean matches(JSBlock t) {
         return t == EMPTY;
      }

      @Override
      public boolean isEmpty() {
         return true;
      }

      @Override
      public String name() {
         return "minecraft:air";
      }

      @Override
      public int metadata() {
         return 0;
      }

      @Override
      public float hardness() {
         return 0.0F;
      }

      @Override
      public boolean isSolid() {
         return false;
      }

      @Override
      public JSItem item() {
         return JSItem.EMPTY;
      }

      @Override
      public JSItem itemDropped() {
         return JSItem.EMPTY;
      }
   }
}
