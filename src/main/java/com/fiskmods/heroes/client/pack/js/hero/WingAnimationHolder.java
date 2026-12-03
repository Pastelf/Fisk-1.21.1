package com.fiskmods.heroes.client.pack.js.hero;

import com.fiskmods.heroes.client.WingPair;
import com.fiskmods.heroes.client.animation.fsk.AnimationType;
import com.fiskmods.heroes.client.animation.fsk.FskAnimation;
import com.fiskmods.heroes.client.animation.fsk.WingAnimation;
import com.fiskmods.heroes.mapper.Accessor;
import com.fiskmods.heroes.pack.accessor.entity.JSEntity;
import java.io.IOException;
import java.util.function.BiConsumer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraft.world.entity.Entity;

/** Uma animação .fsk de asas ligada ao efeito wings (effect.bindAnimation), com a função que dá os dados ({data_0}...). */
@Accessor("JS Renderer Resources")
public class WingAnimationHolder extends ResourceHolder<WingAnimation> {
   BiConsumer<Entity, DataLoader> data;

   public WingAnimationHolder(String key) {
      super(key);
   }

   @Accessor.ParamType("function(JSEntity, DataLoader)")
   @Accessor.ParamNames({"func"})
   @Accessor.Desc("Sets the data collecting function. To supply this animation with data inputs, invoke load(index, data) on the DataLoader in the provided function.")
   public WingAnimationHolder setData(BiConsumer<JSEntity, DataLoader> func) {
      this.data = (t, u) -> func.accept(JSEntity.wrap(t), u);
      return this;
   }

   WingAnimationHolder prime(Entity entity) {
      DataLoader loader = new DataLoader();
      if (this.data != null) { // Port: o original chamava sem conferir; sem setData, os dados ficam em zero
         this.data.accept(entity, loader);
      }

      this.value.prime(entity, loader.array.array());
      return this;
   }

   WingAnimationHolder apply(WingPair pair) {
      this.value.apply(pair);
      return this;
   }

   @Override
   protected void load(ResourceProvider manager) throws IOException {
      this.value = new WingAnimation(FskAnimation.read(manager, ResourceLocation.parse(this.key), AnimationType.WING));
   }
}
