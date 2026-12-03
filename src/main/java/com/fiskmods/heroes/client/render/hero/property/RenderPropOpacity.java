package com.fiskmods.heroes.client.render.hero.property;

import com.fiskmods.heroes.mapper.Accessor;
import com.fiskmods.heroes.pack.accessor.entity.JSEntity;
import java.util.function.BiFunction;
import net.minecraft.world.entity.Entity;

/**
 * A opacidade do traje (Visão intangível, a forma de sombra do Obsidian e do Anti-Monitor): abaixo de 1, o traje sai
 * translúcido e a pele do jogador some.
 * STUB(port): o Effect (o formato antigo de renderer em JSON, JsonHeroRenderer), que nenhum herói do mod usa.
 */
public class RenderPropOpacity extends HeroRenderProp {
   private BiFunction<Entity, String, Number> opacityFunc = (t, u) -> 1;

   @Accessor.ParamType("function(JSEntity, String): returns Double")
   @Accessor.ParamNames({"func"})
   public HeroRenderProp setOpacity(BiFunction<JSEntity, String, Object> func) {
      this.assertInit("setOpacity");
      // Port: o Nashorn pode devolver Integer (um "return 1"); era Double no original, com cast na volta
      this.opacityFunc = (entity, renderLayer) -> func.apply(JSEntity.wrap(entity), renderLayer) instanceof Number n ? n : 1;
      return this;
   }

   float getOpacity(Entity entity, String renderLayer) {
      Number n = this.opacityFunc.apply(entity, renderLayer);
      return n != null ? n.floatValue() : 1.0F; // Port: o original quebrava com um script que não devolve número
   }
}
