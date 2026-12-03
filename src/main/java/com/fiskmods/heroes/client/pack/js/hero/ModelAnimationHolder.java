package com.fiskmods.heroes.client.pack.js.hero;

import com.fiskmods.heroes.client.animation.fsk.AnimationType;
import com.fiskmods.heroes.client.animation.fsk.FskAnimation;
import com.fiskmods.heroes.client.animation.fsk.ModelAnimation;
import com.fiskmods.heroes.client.pack.json.model.TblModelBase;
import com.fiskmods.heroes.mapper.Accessor;
import com.fiskmods.heroes.pack.accessor.entity.JSEntity;
import java.io.IOException;
import java.util.function.BiConsumer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraft.world.entity.Entity;

/**
 * Uma animação .fsk ligada a um recurso MODEL (model.bindAnimation), com a função que dá os dados ({data_0}...).
 * Port: esta classe é vista pelos scripts também no servidor dos GameTests; só o load e o prime/apply (chamados no
 * render) tocam nas classes do modelo.
 */
@Accessor("JS Renderer Resources")
public class ModelAnimationHolder extends ResourceHolder<ModelAnimation> {
   BiConsumer<Entity, DataLoader> data;

   public ModelAnimationHolder(String key) {
      super(key);
   }

   @Accessor.ParamType("function(JSEntity, DataLoader)")
   @Accessor.ParamNames({"func"})
   @Accessor.Desc("Sets the data collecting function. To supply this animation with data inputs, invoke load(index, data) on the DataLoader in the provided function.")
   public ModelAnimationHolder setData(BiConsumer<JSEntity, DataLoader> func) {
      this.data = (t, u) -> func.accept(JSEntity.wrap(t), u);
      return this;
   }

   void setup(TblModelBase m) {
      this.value.setup(m);
   }

   ModelAnimationHolder prime(Entity entity) {
      DataLoader loader = new DataLoader();
      if (this.data != null) { // Port: o original chamava sem conferir; sem setData, os dados ficam em zero
         this.data.accept(entity, loader);
      }

      this.value.prime(entity, loader.array.array());
      return this;
   }

   ModelAnimationHolder apply(TblModelBase m) {
      this.value.apply(m);
      return this;
   }

   @Override
   protected void load(ResourceProvider manager) throws IOException {
      this.value = new ModelAnimation(FskAnimation.read(manager, ResourceLocation.parse(this.key), AnimationType.TBL));
   }
}
