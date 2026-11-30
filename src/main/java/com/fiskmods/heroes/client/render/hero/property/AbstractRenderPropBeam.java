package com.fiskmods.heroes.client.render.hero.property;

import com.fiskmods.heroes.client.pack.js.hero.BeamConstlnHolder;
import com.fiskmods.heroes.client.pack.js.hero.BeamRendererHolder;
import com.fiskmods.heroes.client.pack.js.hero.HolderAccess;
import com.fiskmods.heroes.client.pack.json.beam.JsonBeam;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.mapper.Accessor;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.world.entity.Entity;

/**
 * Um feixe de poder (visão de calor, projeção de energia, raio carregado...): a constelação (de onde saem os feixes), o
 * renderizador do feixe, a cor e a parte do corpo onde ele se prende.
 * Port: a classe Effect interna (o formato antigo dos renderers em JSON) ficou de fora: nenhum herói do mod usa.
 * STUB(port): as partículas no ponto de impacto (setParticles, ParticleHolder) entram com as partículas dos heropacks;
 * por enquanto o setParticles aceita o objeto e não faz nada.
 */
public abstract class AbstractRenderPropBeam extends AbstractRenderPropColor {
   protected BeamConstlnHolder constlnHolder;
   protected BeamRendererHolder rendererHolder;
   protected BodyPart anchor = BodyPart.HEAD;
   protected boolean anchorBody;
   protected boolean hasAnchor;

   @Accessor.ParamNames({"constln"})
   @Accessor.ParamDescs({"The beam constellation resource object"})
   @Accessor.Desc("Sets the beam constellation to use when rendering this beam.")
   public HeroRenderProp setConstellation(BeamConstlnHolder obj) {
      this.constlnHolder = obj;
      return this;
   }

   @Accessor.ParamNames({"beamRenderer"})
   @Accessor.ParamDescs({"The beam renderer resource object"})
   @Accessor.Desc("Sets the beam renderer to use when rendering this beam.")
   public HeroRenderProp setRenderer(BeamRendererHolder obj) {
      this.rendererHolder = obj;
      return this;
   }

   @Accessor.ParamNames({"particles"})
   @Accessor.ParamDescs({"The particle emitter resource object"})
   @Accessor.Desc("Sets the particle emitter to use upon impact of this beam.")
   public HeroRenderProp setParticles(Object obj) {
      return this; // STUB(port): ParticleHolder
   }

   @Accessor.ParamNames({"bodyPart"})
   @Accessor.ParamDescs({"The body part"})
   @Accessor.Desc("Sets this beam to be anchored to the given body part.")
   public HeroRenderProp setAnchor(String s) {
      this.anchor = BodyPart.getOrDefault(s, BodyPart.HEAD);
      this.anchorBody = false;
      this.hasAnchor = true;
      return this;
   }

   /** Port: era o corpo do getAll; separado para os testes. */
   BeamRenderData toData(BeamRenderData defData) {
      List<BeamConstlnHolder.Beam> beams = this.constlnHolder != null ? HolderAccess.getBeams(this.constlnHolder) : null;
      JsonBeam type = this.rendererHolder != null ? HolderAccess.get(this.rendererHolder) : null;
      return defData.copy(beams, this.color.toVector(), type, this.anchor, this.anchorBody, this.hasAnchor);
   }

   public static List<BeamRenderData> getAll(HeroIteration iter, Entity entity, Class<? extends AbstractRenderPropBeam> c, BeamRenderData defData) {
      List<BeamRenderData> list = new ArrayList<>();
      if (iter != null) {
         HeroRenderer.get(iter, entity).getProps(c, entity).forEach(t -> list.add(t.toData(defData)));
      }

      return list.isEmpty() ? Collections.singletonList(defData) : list;
   }
}
