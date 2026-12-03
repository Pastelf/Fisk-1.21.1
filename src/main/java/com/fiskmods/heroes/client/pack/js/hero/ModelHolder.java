package com.fiskmods.heroes.client.pack.js.hero;

import com.fiskmods.heroes.client.pack.json.hero.MultiTexture;
import com.fiskmods.heroes.client.pack.json.model.ITblModel;
import com.fiskmods.heroes.client.pack.json.model.JsonModel;
import com.fiskmods.heroes.client.pack.json.model.TblModelBase;
import com.fiskmods.heroes.mapper.Accessor;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraft.world.entity.Entity;

/**
 * Um modelo do Tabula para o efeito "model" (capacetes, mochilas, garras...), com a textura dele.
 * As animações (bindAnimation: o capacete do mk46, a garra do Dr. Octopus, a mochila da Arraia Negra, o chapéu do Señor
 * Cactus) mexem nos cubos a cada desenho, e os deslocamentos por cubo (getCubeOffset) prendem outros efeitos num cubo.
 * Port: esta classe é vista pelos scripts também no servidor dos GameTests; quem desenha (HeroEffectModel.Renderer)
 * é que usa as classes de render.
 */
@Accessor("JS Renderer Resources")
public class ModelHolder extends ResourceHolder<ITblModel> {
   public final MultiTexture texture = MultiTexture.undefined();
   List<ModelAnimationHolder> animations;
   List<CubeOffset> offsets;
   TblModelBase model;
   TblModelBase modelMirror;
   TblModelBase.CubePairMap cubeMirrorMap;
   boolean generateMirror;

   public ModelHolder(String key) {
      super(key);
   }

   public ModelHolder(ModelHolder other) {
      this(other.key);
      this.value = other.value;
      this.texture.set(other.texture);
      this.animations = other.animations;
      this.offsets = other.offsets;
      this.model = other.model;
      this.modelMirror = other.modelMirror;
      this.cubeMirrorMap = other.cubeMirrorMap;
      this.generateMirror = other.generateMirror;
   }

   @Accessor.ParamNames({"key"})
   @Accessor.ParamDescs({"The namespaced path key corresponding to the animation file to be bound"})
   @Accessor.Desc("Constructs and binds a new model animation to this model.\n\nCan only be invoked during the init() phase.")
   public ModelAnimationHolder bindAnimation(String key) {
      this.assertInit("bindAnimation");
      if (this.animations == null) {
         this.animations = new ArrayList<>();
      }

      ModelAnimationHolder anim = new ModelAnimationHolder(key);
      this.animations.add(anim);
      return anim;
   }

   @Accessor.ParamNames({"name"})
   @Accessor.ParamDescs({"The name of the cube to offset from"})
   @Accessor.Desc("Stores the offset of the cube in this model corresponding to the given name.\n\nCan only be invoked during the init() phase.")
   public CubeOffset getCubeOffset(String name) {
      return this.getCubeOffset(name, null);
   }

   @Accessor.ParamNames({"name", "mirrorName"})
   @Accessor.ParamDescs({"The name of the cube to offset from", "The name of the cube to offset from on the mirrored side"})
   @Accessor.Desc("Stores the offset of the cube in this model corresponding to the given name. The second cube's offset will be used on the \"mirror\" version of the anchor, if the anchor's body part has such an equivalent. This is of course predicated on the anchor's effect's mirror tag being set to true.\n\nCan only be invoked during the init() phase.")
   public CubeOffset getCubeOffset(String name, String mirrorName) {
      this.assertInit("getCubeOffset");
      CubeOffset offset = new CubeOffset(this, name, mirrorName);
      if (this.offsets == null) {
         this.offsets = new ArrayList<>();
      }

      this.offsets.add(offset);
      return offset;
   }

   @Accessor.Desc("Sets this model to render a proper mirrored version of itself for the \"mirror\" version of the effect to which it is bound, assuming the effect in question both 1.) has that tag, and 2.) that tag is set to true.")
   public void generateMirror() {
      this.assertInit("generateMirror");
      this.generateMirror = true;
   }

   @Accessor.Hide
   public boolean isLoaded() {
      return this.model != null;
   }

   @Accessor.Hide
   public boolean shouldGenerateMirror() {
      return this.generateMirror;
   }

   /** O modelo do lado dado (o espelhado, com generateMirror, já com a pose copiada do outro). */
   @Accessor.Hide
   public TblModelBase getModel(boolean mirrored) {
      if (this.generateMirror && mirrored) {
         this.cubeMirrorMap.transferStateMirrored();
         return this.modelMirror;
      }

      return this.model;
   }

   /**
    * Volta o modelo à pose do .tbl e aplica as animações com os dados da entidade. As variáveis das animações ficam
    * presas nos cubos do modelo principal; o espelhado copia a pose dele no getModel.
    */
   @Accessor.Hide
   public void primeAndApply(Entity entity) {
      if (this.animations != null && this.model != null) {
         this.model.resetDefaults();
         this.animations.forEach(t -> t.prime(entity).apply(this.model));
      }
   }

   @Override
   protected void load(ResourceProvider manager) throws IOException {
      this.value = JsonModel.read(manager, ResourceLocation.parse(this.key));
      this.model = null;
      if (this.value != null) {
         this.model = this.value.create();
         if (this.generateMirror) {
            this.modelMirror = this.value.inverted().create();
            this.cubeMirrorMap = this.modelMirror.findPairsFromSource(this.model);
         }

         if (this.animations != null) {
            for (ModelAnimationHolder anim : this.animations) {
               anim.load(manager);
               anim.setup(this.model);
            }
         }

         if (this.offsets != null) {
            this.offsets.forEach(t -> t.setup(this.model));
         }
      }
   }
}
