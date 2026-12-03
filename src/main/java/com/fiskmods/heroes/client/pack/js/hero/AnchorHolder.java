package com.fiskmods.heroes.client.pack.js.hero;

import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.mapper.Accessor;

/**
 * A parte do corpo em que um efeito fica preso, com o deslocamento opcional por um cubo de um recurso MODEL (CubeOffset).
 */
@Accessor.HasDefaultValue
@Accessor("JS Renderer Resources")
public class AnchorHolder {
   private BodyPart defaultPart;
   BodyPart bodyPart;
   CubeOffset offset;
   private boolean ignore;

   public AnchorHolder(BodyPart part) {
      this.bodyPart = part;
      this.defaultPart = part;
   }

   public AnchorHolder(AnchorHolder anchor) {
      this.defaultPart = anchor.defaultPart;
      this.bodyPart = anchor.bodyPart;
      this.offset = anchor.offset;
      this.ignore = anchor.ignore;
   }

   @Accessor.Hide
   public boolean is(BodyPart part) {
      return this.bodyPart == part || this.ignore;
   }

   @Accessor.Hide
   public boolean shouldIgnoreAnchor() {
      return this.ignore;
   }

   @Accessor.Desc("Checks if the body part that this anchor is set to has a symmetrical counterpart. (Such as a left/right)")
   public boolean hasMirror() {
      return this.bodyPart != this.bodyPart.opposite();
   }

   @Accessor.ParamNames({"ignore"})
   @Accessor.Desc("Sets whether or not this anchor should ignore anchoring altogether.")
   public AnchorHolder ignoreAnchor(boolean flag) {
      this.ignore = flag;
      return this;
   }

   @Accessor.ParamNames({"bodyPart"})
   @Accessor.ParamDescs({"The body part"})
   @Accessor.Desc("Sets this anchor to the given body part.")
   public AnchorHolder set(String s) {
      this.bodyPart = BodyPart.getOrDefault(s, this.defaultPart);
      return this;
   }

   @Accessor.ParamNames({"bodyPart", "offset"})
   @Accessor.ParamDescs({"The body part", "The cube offset(s) to apply on top of the anchor's body part offset"})
   @Accessor.Desc("Sets this anchor to the given body part, with an additional offset from a cube / cube pair.")
   public AnchorHolder set(String s, CubeOffset obj) {
      this.offset = obj;
      return this.set(s);
   }

   /** O deslocamento por cubo, se houver e a âncora não for ignorada. */
   @Accessor.Hide
   public CubeOffset getOffset() {
      return this.ignore ? null : this.offset;
   }

   @Accessor.Hide
   public BodyPart getPart() {
      return this.bodyPart;
   }

   @Override
   public String toString() {
      return String.format("Anchor[%s]", this.bodyPart);
   }
}
