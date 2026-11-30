package com.fiskmods.heroes.client.model;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.world.entity.LivingEntity;

/**
 * O modelo dos trajes: o corpo inteiro com textura 64x64 (o formato das skins da 1.8) e uma segunda camada por cima,
 * bem justo no corpo (0,05 de inflação, contra 1,0 da armadura vanilla). O mesmo modelo serve para as 4 peças; cada
 * peça mostra as partes que o renderer pede (showModel).
 *
 * Port: o ModelBiped com ModelRenderers vira um HumanoidModel montado de um LayerDefinition. A segunda camada de
 * cada parte é filha da parte de base, então segue as rotações sem o sync() do original; o bipedHeadwear[0] é o hat
 * do HumanoidModel. A cópia [1] de cada camada (só para o brilho de encantamento) não é mais precisa: o brilho da
 * 1.21 usa o próprio modelo. O hatLayer (usado pelo fixHatLayer) fica para depois.
 * STUB(port): as passadas de render (luzes, transparência, veneno de tutrídio, efeitos dos renderers) e o braço em
 * primeira pessoa (renderArm).
 */
public class ModelBipedMultiLayer extends HumanoidModel<LivingEntity> {
   public static final ModelLayerLocation LAYER = new ModelLayerLocation(FiskHeroes.id("hero_armor"), "main");
   private static ModelBipedMultiLayer instance;

   public final ModelPart bodyL2;
   public final ModelPart rightArmL2;
   public final ModelPart leftArmL2;
   public final ModelPart rightLegL2;
   public final ModelPart leftLegL2;
   public HeroRenderer renderer;
   public int armorSlot;

   public ModelBipedMultiLayer(ModelPart root) {
      super(root);
      this.bodyL2 = this.body.getChild("body_l2");
      this.rightArmL2 = this.rightArm.getChild("right_arm_l2");
      this.leftArmL2 = this.leftArm.getChild("left_arm_l2");
      this.rightLegL2 = this.rightLeg.getChild("right_leg_l2");
      this.leftLegL2 = this.leftLeg.getChild("left_leg_l2");
   }

   /** As medidas e as posições de textura do construtor original. */
   public static LayerDefinition createLayer() {
      float scale = 0.05F;
      float scaleL2 = scale + 0.5F;
      float scaleL3 = scale / 2.0F + 0.5F;
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition root = mesh.getRoot();
      root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(scale)), PartPose.ZERO);
      root.addOrReplaceChild("hat", CubeListBuilder.create().texOffs(32, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(scaleL2)), PartPose.ZERO);
      PartDefinition body = root.addOrReplaceChild(
         "body", CubeListBuilder.create().texOffs(16, 16).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(scale)), PartPose.ZERO
      );
      body.addOrReplaceChild("body_l2", CubeListBuilder.create().texOffs(16, 32).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(scaleL2)), PartPose.ZERO);
      PartDefinition rightArm = root.addOrReplaceChild(
         "right_arm",
         CubeListBuilder.create().texOffs(40, 16).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(scale / 2.0F)),
         PartPose.offsetAndRotation(-5.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.1F)
      );
      rightArm.addOrReplaceChild(
         "right_arm_l2", CubeListBuilder.create().texOffs(40, 32).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(scaleL3)), PartPose.ZERO
      );
      PartDefinition leftArm = root.addOrReplaceChild(
         "left_arm",
         CubeListBuilder.create().texOffs(32, 48).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(scale / 2.0F)),
         PartPose.offsetAndRotation(5.0F, 2.0F, 0.0F, 0.0F, 0.0F, -0.1F)
      );
      leftArm.addOrReplaceChild(
         "left_arm_l2", CubeListBuilder.create().texOffs(48, 48).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(scaleL3)), PartPose.ZERO
      );
      PartDefinition rightLeg = root.addOrReplaceChild(
         "right_leg", CubeListBuilder.create().texOffs(0, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(scale)), PartPose.offset(-1.9F, 12.0F, 0.1F)
      );
      rightLeg.addOrReplaceChild(
         "right_leg_l2", CubeListBuilder.create().texOffs(0, 32).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(scaleL2)), PartPose.ZERO
      );
      PartDefinition leftLeg = root.addOrReplaceChild(
         "left_leg", CubeListBuilder.create().texOffs(16, 48).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(scale)), PartPose.offset(1.9F, 12.0F, 0.1F)
      );
      leftLeg.addOrReplaceChild(
         "left_leg_l2", CubeListBuilder.create().texOffs(0, 48).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(scaleL2)), PartPose.ZERO
      );
      return LayerDefinition.create(mesh, 64, 64);
   }

   /** Port: o original guardava um modelo em cada HeroRenderer; aqui é um só, refeito a cada reload de recursos. */
   public static ModelBipedMultiLayer get() {
      if (instance == null) {
         instance = new ModelBipedMultiLayer(Minecraft.getInstance().getEntityModels().bakeLayer(LAYER));
      }

      return instance;
   }

   public static void invalidate() {
      instance = null;
   }
}
