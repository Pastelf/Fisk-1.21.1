package com.fiskmods.heroes.client.pack.json.hero;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;

public enum BodyPart {
   HEAD("head"),
   HEADWEAR("headwear"),
   BODY("body"),
   RIGHT_ARM("rightArm"),
   LEFT_ARM("leftArm"),
   RIGHT_LEG("rightLeg"),
   LEFT_LEG("leftLeg");

   public final String name;

   private BodyPart(String s) {
      this.name = s;
   }

   /** Port: ModelRenderer virou ModelPart; o bipedHeadwear é o hat do HumanoidModel. */
   public ModelPart getPart(HumanoidModel<?> model) {
      switch (this) {
         case HEAD:
            return model.head;
         case HEADWEAR:
            return model.hat;
         case BODY:
            return model.body;
         case LEFT_ARM:
            return model.leftArm;
         case LEFT_LEG:
            return model.leftLeg;
         case RIGHT_ARM:
            return model.rightArm;
         case RIGHT_LEG:
            return model.rightLeg;
         default:
            return null;
      }
   }

   /**
    * A segunda camada (a "L2" das skins da 1.8) de cada parte. Port: no original eram dois ModelRenderer (o segundo só
    * para o brilho de encantamento); aqui é um só, filho da parte de base, que já segue as rotações dela.
    */
   public ModelPart getPartL2(ModelBipedMultiLayer model) {
      switch (this) {
         case HEAD:
            return model.hat;
         case BODY:
            return model.bodyL2;
         case LEFT_ARM:
            return model.leftArmL2;
         case LEFT_LEG:
            return model.leftLegL2;
         case RIGHT_ARM:
            return model.rightArmL2;
         case RIGHT_LEG:
            return model.rightLegL2;
         case HEADWEAR:
         default:
            return null;
      }
   }

   public BodyPart opposite() {
      switch (this) {
         case LEFT_ARM:
            return RIGHT_ARM;
         case LEFT_LEG:
            return RIGHT_LEG;
         case RIGHT_ARM:
            return LEFT_ARM;
         case RIGHT_LEG:
            return LEFT_LEG;
         default:
            return this;
      }
   }

   public static BodyPart get(String name) {
      for (BodyPart part : values()) {
         if (name.equals(part.name)) {
            return part;
         }
      }

      return null;
   }

   public static BodyPart getOrDefault(String name, BodyPart def) {
      BodyPart part = get(name);
      return part != null ? part : def;
   }
}
