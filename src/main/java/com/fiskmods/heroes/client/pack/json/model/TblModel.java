package com.fiskmods.heroes.client.pack.json.model;

import java.util.ArrayList;
import java.util.List;

/** Um modelo do Tabula no formato 2 a 4 (o model.json dentro do .tbl), lido pelo Gson. */
public class TblModel implements ITblModel {
   private int textureWidth;
   private int textureHeight;
   private List<TblCube> cubes = new ArrayList<>();

   @Override
   public TblModelBase create() {
      return new TblModelBase(this.cubes, this.textureWidth, this.textureHeight);
   }

   @Override
   public TblModel copy() {
      TblModel m = new TblModel();
      m.textureWidth = this.textureWidth;
      m.textureHeight = this.textureHeight;
      this.cubes.forEach(t -> m.cubes.add(t.copy()));
      return m;
   }

   @Override
   public TblModel inverted() {
      TblModel m = this.copy();
      m.cubes.forEach(TblCube::invert);
      return m;
   }

   @Override
   public ITblModel inflated(float amount) {
      TblModel m = this.copy();
      m.cubes.forEach(t -> t.inflate(amount));
      return m;
   }
}
