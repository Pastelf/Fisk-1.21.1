package com.fiskmods.heroes.client.render.hero.property;

import com.fiskmods.heroes.client.pack.js.hero.CloudHolder;
import com.fiskmods.heroes.client.pack.js.hero.HolderAccess;
import com.fiskmods.heroes.client.pack.json.cloud.JsonCloud;
import com.fiskmods.heroes.mapper.Accessor;

/** Uma propriedade que solta uma nuvem de partículas. Port: o Effect (o formato antigo em JSON) ficou de fora. */
public abstract class AbstractRenderPropCloud extends HeroRenderProp {
   protected CloudHolder cloudHolder;

   @Accessor.ParamNames({"cloud"})
   @Accessor.ParamDescs({"The particle cloud resource object"})
   @Accessor.Desc("Sets the particle cloud to emit when moving.")
   public HeroRenderProp setCloud(CloudHolder obj) {
      this.cloudHolder = obj;
      return this;
   }

   JsonCloud getCloud() {
      return this.cloudHolder != null ? HolderAccess.get(this.cloudHolder) : null;
   }
}
