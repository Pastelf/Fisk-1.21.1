package com.fiskmods.heroes.client.pack.json.model;

import java.util.List;
import java.util.Objects;

public abstract class AbstractTblCube {
   protected abstract AbstractTblModelRenderer instantiate(TblModelBase model);

   protected abstract AbstractTblCube copy();

   protected abstract void invert();

   protected abstract void inflate(float amount);

   protected abstract boolean isHidden();

   protected abstract List<? extends AbstractTblCube> getChildren();

   public AbstractTblModelRenderer create(TblModelBase model) {
      if (this.isHidden()) {
         return null;
      } else {
         AbstractTblModelRenderer shape = this.instantiate(model);
         this.getChildren().stream().map(t -> t.create(model)).filter(Objects::nonNull).forEach(shape::addChild);
         return shape;
      }
   }
}
