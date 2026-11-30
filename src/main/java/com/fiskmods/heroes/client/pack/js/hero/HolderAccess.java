package com.fiskmods.heroes.client.pack.js.hero;

import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.util.Phase;
import java.io.IOException;
import java.util.List;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/** STUB(port): só os acessos dos recursos já portados; os de constelações de feixes, malhas e asas vêm com eles. */
public class HolderAccess {
   public static void init(InitializableResource resource) {
      resource.init = true;
   }

   public static void load(LoadableResource resource, ResourceProvider manager) throws IOException {
      resource.load(manager);
   }

   public static void tick(TickableResource resource, LivingEntity entity, HeroIteration iter, int slot, Phase phase) {
      resource.tick(entity, iter, slot, phase);
   }

   public static <T> T get(ResourceHolder<T> resource) {
      return resource.value;
   }

   public static boolean isActive(AnimationHolder anim, Entity entity) {
      return anim.predicate == null || anim.predicate.test(entity);
   }

   public static float[] getData(AnimationHolder anim, Entity entity) {
      return anim.getData(entity);
   }

   public static void addDependant(AnimationHolder value) {
      value.dependants++;
   }

   public static List<ShapeHolder.Line> getLines(ShapeHolder shape) {
      return shape.lines;
   }
}
