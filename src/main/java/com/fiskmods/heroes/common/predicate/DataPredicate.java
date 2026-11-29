package com.fiskmods.heroes.common.predicate;

import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import java.util.function.BiPredicate;
import java.util.function.Predicate;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public interface DataPredicate extends BiPredicate<LivingEntity, HeroIteration> {
   default DataPredicate and(Predicate<? super LivingEntity> p) {
      return this.and((e, h) -> p.test(e));
   }

   default DataPredicate andH(Predicate<? super HeroIteration> p) {
      return this.and((e, h) -> p.test(h));
   }

   default DataPredicate or(Predicate<? super LivingEntity> p) {
      return this.or((e, h) -> p.test(e));
   }

   default DataPredicate orH(Predicate<? super HeroIteration> p) {
      return this.or((e, h) -> p.test(h));
   }

   @Override
   default DataPredicate and(BiPredicate<? super LivingEntity, ? super HeroIteration> other) {
      return (e, h) -> this.test(e, h) && other.test(e, h);
   }

   @Override
   default DataPredicate or(BiPredicate<? super LivingEntity, ? super HeroIteration> other) {
      return (e, h) -> this.test(e, h) || other.test(e, h);
   }

   default boolean test(Entity entity, HeroIteration iter) {
      return entity instanceof LivingEntity && this.test((LivingEntity)entity, iter);
   }

   default boolean test(Entity entity) {
      return this.test(entity, HeroTracker.iter(entity));
   }

   default boolean test(LivingEntity entity) {
      return this.test(entity, HeroTracker.iter(entity));
   }
}
