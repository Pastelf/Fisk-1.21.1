package com.fiskmods.heroes.client.pack.json.model;

import java.util.ArrayList;
import java.util.List;

/** Um cubo do Tabula (formato 2 a 4), com os campos do JSON. */
public class TblCube extends AbstractTblCube {
   String name;
   int[] dimensions = new int[3];
   float[] position = new float[3];
   float[] offset = new float[3];
   float[] rotation = new float[3];
   float[] scale = new float[3];
   int[] txOffset = new int[2];
   boolean txMirror;
   float mcScale;
   boolean hidden;
   private List<TblCube> children = new ArrayList<>();

   @Override
   protected AbstractTblModelRenderer instantiate(TblModelBase model) {
      return new TblModelRenderer(model, this);
   }

   @Override
   protected TblCube copy() {
      TblCube c = new TblCube();
      c.name = this.name;
      System.arraycopy(this.dimensions, 0, c.dimensions, 0, 3);
      System.arraycopy(this.position, 0, c.position, 0, 3);
      System.arraycopy(this.offset, 0, c.offset, 0, 3);
      System.arraycopy(this.rotation, 0, c.rotation, 0, 3);
      System.arraycopy(this.scale, 0, c.scale, 0, 3);
      System.arraycopy(this.txOffset, 0, c.txOffset, 0, 2);
      c.txMirror = this.txMirror;
      c.mcScale = this.mcScale;
      c.hidden = this.hidden;
      this.children.forEach(t -> c.children.add(t.copy()));
      return c;
   }

   @Override
   protected void invert() {
      this.offset[0] = -(this.dimensions[0] + this.offset[0]);
      this.position[0] = this.position[0] * -1.0F;
      this.rotation[1] = this.rotation[1] * -1.0F;
      this.rotation[2] = this.rotation[2] * -1.0F;
      this.txMirror = !this.txMirror;
      this.children.forEach(TblCube::invert);
   }

   @Override
   protected void inflate(float amount) {
      this.mcScale += amount;
      this.children.forEach(t -> t.inflate(amount));
   }

   @Override
   protected boolean isHidden() {
      return this.hidden;
   }

   @Override
   protected List<? extends AbstractTblCube> getChildren() {
      return this.children;
   }
}
