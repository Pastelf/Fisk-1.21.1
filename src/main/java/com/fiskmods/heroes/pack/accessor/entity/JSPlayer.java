package com.fiskmods.heroes.pack.accessor.entity;

import com.fiskmods.heroes.mapper.Accessor;
import com.fiskmods.heroes.pack.accessor.JSControlPoint;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.network.chat.Component;

@Accessor
public class JSPlayer extends JSEntityLiving {
   public static final JSPlayer NULL = new JSPlayer.Null();
   protected final Player player;

   protected JSPlayer(Player player) {
      super(player);
      this.player = player;
   }

   public static JSPlayer wrapPlayer(Entity entity) {
      return entity instanceof Player ? new JSPlayer((Player)entity) : NULL;
   }

   @Override
   public String type() {
      return AccessorType.PLAYER.name();
   }

   @Override
   public boolean is(String type) {
      return AccessorType.PLAYER.matches(type) || super.is(type);
   }

   @Override
   public JSEntity as(String type) {
      return (JSEntity)(AccessorType.PLAYER.matches(type) ? this : super.as(type));
   }

   @Override
   public boolean isPlayer() {
      return true;
   }

   @Override
   public JSPlayer asPlayer() {
      return this;
   }

   @Override
   public String getEntityName() {
      return "Player";
   }

   @Accessor.Desc("Checks if this player is in creative mode.")
   public boolean isCreativeMode() {
      return this.player.getAbilities().instabuild;
   }

   @Accessor.Desc("Gets the current food hunger level of this player, in half-haunches.")
   public int getFoodLevel() {
      return this.player.getFoodData().getFoodLevel();
   }

   @Accessor.Desc("Gets the current food saturation level of this player.")
   public float getFoodSaturation() {
      return this.player.getFoodData().getSaturationLevel();
   }

   @Accessor.Desc("Gets the current total amount of experience points held by this player.")
   public int getExperience() {
      return this.player.totalExperience;
   }

   @Accessor.Desc("Gets the current experience level that this player is at.")
   public int getExperienceLevel() {
      return this.player.experienceLevel;
   }

   @Accessor.Desc("Checks if this player is currently using an item (e.g., bow, food, sword) by holding down the useItemButton (right-click).")
   public boolean isUsingItem() {
      return this.player.isUsingItem();
   }

   @Accessor.Desc("Checks if this player is currently using an item (e.g., sword) to block by holding down the useItemButton (right-click).")
   public boolean isBlocking() {
      return this.player.isBlocking();
   }

   @Accessor.Desc("Checks if this player is currently standing within a FiskTag control point.")
   public boolean isInControlPoint() {
      // STUB(port): FiskTag fica de fora; nunca há ponto de controle.
      return false;
   }

   @Accessor.Desc("Gets the FiskTag control point that this player is currently standing within, if any.")
   public JSControlPoint getControlPointIn() {
      // STUB(port): FiskTag fica de fora; nunca há ponto de controle.
      return JSControlPoint.EMPTY;
   }

   @Accessor.ParamNames({"obj"})
   @Accessor.Desc("Prints any string of text to this player's chat.")
   public void addChatMessage(Object obj) {
      this.player.sendSystemMessage(Component.literal(String.valueOf(obj)));
   }

   private static class Null extends JSPlayer {
      public Null() {
         super(null);
      }

      @Override
      public boolean isDisplayStand() {
         return false;
      }

      @Override
      public boolean isBookPlayer() {
         return false;
      }

      @Override
      public boolean isCreativeMode() {
         return false;
      }

      @Override
      public int getFoodLevel() {
         return 0;
      }

      @Override
      public float getFoodSaturation() {
         return 0.0F;
      }

      @Override
      public int getExperience() {
         return 0;
      }

      @Override
      public int getExperienceLevel() {
         return 0;
      }

      @Override
      public boolean isUsingItem() {
         return false;
      }

      @Override
      public boolean isBlocking() {
         return false;
      }

      @Override
      public boolean isInControlPoint() {
         return false;
      }

      @Override
      public JSControlPoint getControlPointIn() {
         return JSControlPoint.EMPTY;
      }

      @Override
      public void addChatMessage(Object obj) {
      }
   }
}
