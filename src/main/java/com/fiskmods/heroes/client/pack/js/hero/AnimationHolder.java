package com.fiskmods.heroes.client.pack.js.hero;

import com.fiskmods.heroes.client.animation.fsk.AnimationType;
import com.fiskmods.heroes.client.animation.fsk.BodyAnimation;
import com.fiskmods.heroes.client.animation.fsk.FskAnimation;
import com.fiskmods.heroes.mapper.Accessor;
import com.fiskmods.heroes.pack.accessor.entity.JSEntity;
import java.io.IOException;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraft.world.entity.Entity;

@Accessor("JS Renderer Resources")
public class AnimationHolder extends ResourceHolder<BodyAnimation> {
   Predicate<Entity> predicate;
   BiConsumer<Entity, DataLoader> data;
   int dependants;
   @Accessor.Desc("Controls the order in which this animation plays in relation to others. Lower priority animations are applied first, while higher priorities apply last.")
   public float priority;

   public AnimationHolder(String key) {
      super(key);
   }

   @Accessor.ParamType("function(JSEntity): returns Boolean")
   @Accessor.ParamNames({"func"})
   @Accessor.Desc("Sets a condition which must be fulfilled for this animation to apply.")
   public AnimationHolder setCondition(Predicate<JSEntity> p) {
      this.predicate = t -> p.test(JSEntity.wrap(t));
      return this;
   }

   @Accessor.ParamType("function(JSEntity, DataLoader)")
   @Accessor.ParamNames({"func"})
   @Accessor.Desc("Sets the data collecting function. To supply this animation with data inputs, invoke load(index, data) on the DataLoader in the provided function.")
   public AnimationHolder setData(BiConsumer<JSEntity, DataLoader> func) {
      this.data = (t, u) -> func.accept(JSEntity.wrap(t), u);
      return this;
   }

   float[] getData(Entity entity) {
      if (this.data == null) {
         return new float[0];
      } else {
         DataLoader loader = new DataLoader();
         this.data.accept(entity, loader);
         return loader.array.array();
      }
   }

   @Override
   protected void load(ResourceProvider manager) throws IOException {
      this.value = new BodyAnimation(FskAnimation.read(manager, ResourceLocation.parse(this.key), AnimationType.BIPED));
   }
}
