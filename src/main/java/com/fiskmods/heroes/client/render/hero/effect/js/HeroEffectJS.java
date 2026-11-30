package com.fiskmods.heroes.client.render.hero.effect.js;

import com.fiskmods.heroes.client.pack.js.hero.InitializableResource;
import com.fiskmods.heroes.client.render.hero.HeroRendererJS;
import com.fiskmods.heroes.mapper.Accessor;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.server.packs.resources.ResourceProvider;

/**
 * Um efeito de renderer (renderer.createEffect). Port: o registro guarda fábricas, no lugar do newInstance por
 * reflexão da classe.
 */
public abstract class HeroEffectJS extends InitializableResource {
   private static final Map<String, Supplier<? extends HeroEffectJS>> REGISTRY = new HashMap<>();
   protected HeroRendererJS renderer;
   protected boolean rendered;

   public static void register(String key, Supplier<? extends HeroEffectJS> value) {
      REGISTRY.put(key, value);
   }

   public static boolean isRegistered(String key) {
      return REGISTRY.containsKey(key);
   }

   public static HeroEffectJS create(String key) {
      Supplier<? extends HeroEffectJS> factory = REGISTRY.get(key);
      if (factory == null) {
         throw new IllegalArgumentException(String.format("Unknown hero effect '%s'", key));
      }

      return factory.get();
   }

   HeroEffectJS contextualize(HeroRendererJS r) {
      this.renderer = r;
      this.rendered = false;
      return this;
   }

   @Accessor.Desc("Renders this effect in its current state. render() may be invoked multiple times in a single frame to render this effect multiple times, often with different properties.\n\nONLY invoke during the render() phase!")
   public void render() {
      if (this.renderer != null) {
         this.renderer.commitEffect(this.createRenderer(), this.shouldRenderLast());
         this.rendered = true;
      }
   }

   @Override
   protected void load(ResourceProvider manager) throws IOException {
   }

   protected boolean shouldRenderLast() {
      return false;
   }

   protected abstract HeroEffectRenderer createRenderer();
}
