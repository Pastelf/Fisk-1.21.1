package com.fiskmods.heroes.pack.accessor.entity;

import com.fiskmods.heroes.common.entity.player.DisplayEntity;
import com.fiskmods.heroes.pack.accessor.JSAnimal;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;

public enum AccessorType {
   ENTITY(t -> true, JSEntity.class, JSEntity::wrap),
   LIVING(LivingEntity.class::isInstance, JSEntity.class, JSEntity::wrap),
   PLAYER(Player.class::isInstance, JSPlayer.class, JSPlayer::wrapPlayer),
   TENTACLE(t -> false /* STUB(port): EntityTentacle ainda não existe */, JSTentacle.class, JSTentacle::wrap),
   ANIMAL(Animal.class::isInstance, JSAnimal.class, JSAnimal::wrap),
   OWNABLE(OwnableEntity.class::isInstance, JSOwnable.class, JSOwnable::wrap),
   TAMEABLE(TamableAnimal.class::isInstance, JSTameable.class, JSTameable::wrap),
   SHEEP(Sheep.class::isInstance, JSSheep.class, JSSheep::wrap),
   SKELETON(AbstractSkeleton.class::isInstance, JSSkeleton.class, JSSkeleton::wrap),
   SLIME(Slime.class::isInstance, JSSlime.class, JSSlime::wrap),
   CACTUS(t -> false /* STUB(port): EntityCactus ainda não existe */, JSCactus.class, JSCactus::wrap),
   SHADOWDOME(t -> false /* STUB(port): EntityShadowDome ainda não existe */, JSShadowDome.class, JSShadowDome::wrap),
   DISPLAY(DisplayEntity.class::isInstance, JSDisplayEntity.class, JSDisplayEntity::wrap);

   private final Predicate<Object> pred;
   private final Function<Entity, JSEntity> func;
   public final Class type;

   private AccessorType(Predicate<Object> p, Class c, Function<Entity, JSEntity> f) {
      this.pred = p;
      this.func = f;
      this.type = c;
   }

   public boolean is(Object obj) {
      return this.pred.test(obj);
   }

   public JSEntity as(Entity entity) {
      return this.func.apply(entity);
   }

   public boolean matches(String type) {
      return this.name().equals(type);
   }

   public static AccessorType get(String type) {
      try {
         return valueOf(type);
      } catch (IllegalArgumentException var2) {
         throw new IllegalArgumentException(String.format("Unknown accessor type: '%s'", type));
      }
   }

   public static Entity getEntity(JSEntity entity) {
      return (Entity)(entity instanceof JSEntityLiving
         ? ((JSEntityLiving)entity).entity
         : (entity instanceof JSEntityGeneric ? ((JSEntityGeneric)entity).entity : null));
   }
}
