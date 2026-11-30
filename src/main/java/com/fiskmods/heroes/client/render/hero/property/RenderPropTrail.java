package com.fiskmods.heroes.client.render.hero.property;

import com.fiskmods.heroes.client.SHResourceHandler;
import com.fiskmods.heroes.client.pack.js.hero.HolderAccess;
import com.fiskmods.heroes.client.pack.js.hero.TrailHolder;
import com.fiskmods.heroes.client.pack.json.trail.JsonTrail;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.speedster.TrailHandler;
import com.fiskmods.heroes.mapper.Accessor;
import com.fiskmods.heroes.util.Phase;
import net.minecraft.world.entity.LivingEntity;

/**
 * O rastro do speedster.
 * STUB(port): os raios na esteira (a esteira ainda não existe) e o RenderPropTrail.Effect dos renderers em JSON
 * (nenhum herói do mod usa) entram com a esteira e o JsonHeroRenderer.
 */
public class RenderPropTrail extends HeroRenderProp {
   private TrailHolder trailHolder;

   @Accessor.ParamNames({"trail"})
   @Accessor.ParamDescs({"The trail resource object"})
   @Accessor.Desc("Sets the trail to render when moving.")
   public HeroRenderProp setTrail(TrailHolder obj) {
      this.trailHolder = obj;
      return this;
   }

   JsonTrail getTrail() {
      JsonTrail trail = this.trailHolder != null ? HolderAccess.get(this.trailHolder) : null;
      // Port: o original devolvia null com o holder ainda sem carregar; aqui fica o Velocity 9, como sem holder.
      return trail != null ? trail : SHResourceHandler.getV9Trail();
   }

   @Override
   void onClientTick(LivingEntity entity, HeroIteration iter, int slot, Phase phase) {
      if (this.trailHolder != null && (slot < 0 || slot == iter.hero.getCorePieceOfSet())) {
         TrailHandler.tick(entity, this.getTrail(), phase, this.isActive(entity));
      }
   }
}
