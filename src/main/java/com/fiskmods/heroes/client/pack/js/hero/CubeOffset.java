package com.fiskmods.heroes.client.pack.js.hero;

import com.fiskmods.heroes.client.pack.json.model.AbstractTblModelRenderer;
import com.fiskmods.heroes.client.pack.json.model.TblModelBase;
import com.fiskmods.heroes.mapper.Accessor;

/**
 * O deslocamento de um cubo de um recurso MODEL (model.getCubeOffset): um efeito preso numa parte do corpo com este
 * deslocamento acompanha o cubo, inclusive quando a animação do modelo o mexe (o booster da mochila da Arraia Negra).
 * Port: o postRender (a conta com o GL) foi para o AbstractHeroEffectPositioned.Renderer, que tem a PoseStack; aqui
 * ficam só os cubos, para esta classe (vista pelos scripts também no servidor dos GameTests) não tocar no render.
 */
@Accessor("JS Renderer Resources")
public class CubeOffset {
   final ModelHolder modelHolder;
   private final String name;
   private final String nameMirror;
   private AbstractTblModelRenderer cube;
   private AbstractTblModelRenderer cubeMirror;

   public CubeOffset(ModelHolder modelHolder, String name, String nameMirror) {
      this.modelHolder = modelHolder;
      this.name = name;
      this.nameMirror = nameMirror;
   }

   /** O cubo do lado dado (o do nome espelhado, se houver), ou null se o modelo não o tem. */
   @Accessor.Hide
   public AbstractTblModelRenderer getCube(boolean isMirrored) {
      return isMirrored && this.cubeMirror != null ? this.cubeMirror : this.cube;
   }

   /** Anima o modelo do cubo com os dados da entidade (o HolderAccess.primeAndApply(AnchorHolder, ...) do original). */
   @Accessor.Hide
   public void primeAndApply(net.minecraft.world.entity.Entity entity) {
      if (this.modelHolder != null) {
         this.modelHolder.primeAndApply(entity);
      }
   }

   @Accessor.Hide
   public boolean shouldGenerateMirror() {
      return this.modelHolder.generateMirror;
   }

   void setup(TblModelBase model) {
      this.cube = model.get(this.name);
      if (this.nameMirror != null) {
         this.cubeMirror = model.get(this.nameMirror);
      }
   }
}
