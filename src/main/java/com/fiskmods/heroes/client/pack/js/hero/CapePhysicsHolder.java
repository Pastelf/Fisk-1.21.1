package com.fiskmods.heroes.client.pack.js.hero;

import com.fiskmods.heroes.client.pack.json.hero.SlotType;
import com.fiskmods.heroes.client.render.Cape;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.mapper.Accessor;
import com.fiskmods.heroes.pack.accessor.entity.AccessorType;
import com.fiskmods.heroes.pack.accessor.entity.JSEntity;
import com.fiskmods.heroes.util.Phase;
import java.util.function.Function;
import net.minecraft.world.entity.LivingEntity;

/**
 * Os parâmetros da física da capa (peso, abertura, tremulação...); a cada tick do cliente, atualiza a capa da entidade
 * (Cape). Port: esta classe é vista pelos scripts também no servidor dos GameTests; ela só chega no Cape no tick do
 * cliente e nos getters chamados no render.
 */
@Accessor("JS Renderer Resources")
public class CapePhysicsHolder extends TickableResource {
   private SlotType slot = SlotType.CHESTPLATE;
   private Function<JSEntity, Void> tickFunction;
   public float weight = 1.4F;
   public float maxFlare = 0.1F;
   public float flareDegree = 1.0F;
   public float flareFactor = 1.0F;
   public float flareElasticity = 3.0F;
   public float headingAngle = 90.0F;
   public float restAngle;
   public float restFlare;
   public float idleFlutter = 0.15F;
   public float flutterSpeed = 0.5F;
   public float flutterFactor = 1.0F;

   public CapePhysicsHolder(String key) { // a chave do createResource é ignorada (os scripts passam null)
   }

   @Accessor.ParamNames({"slot"})
   @Accessor.ParamDescs({"The slot based on which the physics will be calculated"})
   @Accessor.Desc("Sets which armor piece of this suit the cape physics will be calculated based on.")
   public CapePhysicsHolder setSlot(String slotName) {
      try {
         this.slot = SlotType.valueOf(slotName);
         return this;
      } catch (IllegalArgumentException e) {
         throw new IllegalArgumentException(String.format("Unknown slot type '%s'", slotName), e);
      }
   }

   public CapePhysicsHolder setTickHandler(Function<JSEntity, Void> func) {
      this.tickFunction = func;
      return this;
   }

   @Accessor.ParamNames({"entity"})
   public float getCurve(JSEntity entity) {
      return Cape.get(AccessorType.getEntity(entity)).getCurve();
   }

   @Accessor.ParamNames({"entity"})
   public float getFlare(JSEntity entity) {
      return Cape.get(AccessorType.getEntity(entity)).getFlare();
   }

   @Accessor.ParamNames({"entity"})
   public float getFlutter(JSEntity entity) {
      return Cape.get(AccessorType.getEntity(entity)).getFlutter();
   }

   @Override
   protected void tick(LivingEntity entity, HeroIteration iter, int slot, Phase phase) {
      if (phase == Phase.START && (slot < 0 || slot == this.slot.ordinal())) {
         if (this.tickFunction != null) {
            this.tickFunction.apply(JSEntity.wrap(entity));
         }

         Cape.CAPES.computeIfAbsent(entity.getUUID(), k -> new Cape()).tick(entity, this);
      }
   }
}
