package com.fiskmods.heroes.client.render.hero.property;

import com.fiskmods.heroes.client.pack.js.hero.CachedColor;
import com.fiskmods.heroes.common.hero.HeroIteration;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/**
 * Uma propriedade que só tem uma cor (os raios, a energia...).
 * Port: a classe Effect interna (o formato antigo dos renderers em JSON, HeroEffectJson) ficou de fora: nenhum herói
 * do mod usa.
 */
public abstract class AbstractRenderPropColor extends HeroRenderProp {
   public CachedColor color = new CachedColor();

   public static Vec3 get(HeroIteration iter, Entity entity, Class<? extends AbstractRenderPropColor> c, Vec3 defColor) {
      return get(iter, entity, c, t -> t.color.toVector(), defColor);
   }

   public static int get(HeroIteration iter, Entity entity, Class<? extends AbstractRenderPropColor> c, int defColor) {
      return get(iter, entity, c, t -> t.color.getHex(), Integer.valueOf(defColor));
   }

   public static float[] get(HeroIteration iter, Entity entity, Class<? extends AbstractRenderPropColor> c, float[] defColor) {
      return get(iter, entity, c, t -> t.color.getRGB(), defColor);
   }
}
