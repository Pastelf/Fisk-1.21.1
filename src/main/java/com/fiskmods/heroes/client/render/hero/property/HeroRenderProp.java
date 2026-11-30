package com.fiskmods.heroes.client.render.hero.property;

import com.fiskmods.heroes.client.pack.js.hero.InitializableResource;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.mapper.Accessor;
import com.fiskmods.heroes.pack.accessor.entity.JSEntity;
import com.fiskmods.heroes.util.Phase;
import com.google.common.collect.HashBiMap;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/**
 * Uma propriedade de renderer (renderer.bindProperty).
 * Port: o registro guarda também a fábrica (Supplier), no lugar de criar a classe por reflexão (newInstance).
 * STUB(port): o HeroRenderer.Pass (passadas de render) e o getHex (cores em cache) entram com as propriedades que os usam.
 */
public abstract class HeroRenderProp extends InitializableResource {
   private static final HashBiMap<String, Class<? extends HeroRenderProp>> REGISTRY = HashBiMap.create();
   private static final Map<String, Supplier<? extends HeroRenderProp>> FACTORIES = new HashMap<>();
   Predicate<Entity> predicate;

   public static <T extends HeroRenderProp> void register(String key, Class<T> value, Supplier<T> factory) {
      REGISTRY.put(key, value);
      FACTORIES.put(key, factory);
   }

   public static Class<? extends HeroRenderProp> get(String key) {
      return REGISTRY.get(key);
   }

   public static String getKey(Class<? extends HeroRenderProp> value) {
      return REGISTRY.inverse().get(value);
   }

   /** @return null se a propriedade ainda não foi portada. */
   public static HeroRenderProp create(String key) {
      Supplier<? extends HeroRenderProp> factory = FACTORIES.get(key);
      return factory != null ? factory.get() : null;
   }

   public static HashBiMap<String, Class<? extends HeroRenderProp>> getRegistry() {
      return REGISTRY;
   }

   @Accessor.ParamType("function(JSEntity): returns Boolean")
   @Accessor.ParamNames({"func"})
   @Accessor.Desc("Sets the condition under which this property is enabled. By default, the condition is always true.")
   public HeroRenderProp setCondition(Function<JSEntity, Boolean> func) {
      this.predicate = t -> func.apply(JSEntity.wrap(t));
      return this;
   }

   protected final boolean isActive(Entity entity) {
      return this.predicate == null || this.predicate.test(entity);
   }

   void onClientTick(LivingEntity entity, HeroIteration iter, int slot, Phase phase) {
   }

   @Override
   protected void load(ResourceProvider manager) throws IOException {
   }

   public static <T extends HeroRenderProp, V> V get(HeroIteration iter, Entity entity, Class<T> c, Function<T, V> func, V defValue) {
      if (iter != null) {
         HeroRenderer renderer = HeroRenderer.get(iter, entity);
         T effect = renderer.getProp(c, entity);
         if (effect != null) {
            return func.apply(effect);
         }
      }

      return defValue;
   }

   public static <T extends HeroRenderProp, V> V get(HeroIteration iter, Entity entity, Class<T> c, BiFunction<HeroRenderer, T, V> func, V defValue) {
      if (iter != null) {
         HeroRenderer renderer = HeroRenderer.get(iter, entity);
         T effect = renderer.getProp(c, entity);
         if (effect != null) {
            return func.apply(renderer, effect);
         }
      }

      return defValue;
   }
}
