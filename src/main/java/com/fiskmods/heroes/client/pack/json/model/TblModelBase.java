package com.fiskmods.heroes.client.pack.json.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Um modelo do Tabula montado: as partes de cima e as partes por nome.
 * Port: o ModelBase saiu (só guardava o tamanho da textura). STUB(port): getBounds (Mocap) entra com quem usa.
 */
public class TblModelBase {
   public final int textureWidth;
   public final int textureHeight;
   protected final List<AbstractTblModelRenderer> rootShapes = new ArrayList<>();
   private final Map<String, AbstractTblModelRenderer> shapeMap = new HashMap<>();

   public TblModelBase(List<? extends AbstractTblCube> cubes, int texWidth, int texHeight) {
      this.textureWidth = texWidth;
      this.textureHeight = texHeight;
      cubes.stream().map(t -> t.create(this)).filter(Objects::nonNull).forEach(this.rootShapes::add);
   }

   void add(AbstractTblModelRenderer r) {
      this.shapeMap.put(r.boxName, r);
   }

   public AbstractTblModelRenderer get(String name) {
      return this.shapeMap.get(name);
   }

   public void render(PoseStack pose, VertexConsumer buffer, int light, int overlay, int color, float scale) {
      this.rootShapes.forEach(t -> t.render(pose, buffer, light, overlay, color, scale));
   }

   public CubePairMap findPairsFromSource(TblModelBase source) {
      List<CubePair> pairs = new ArrayList<>();
      source.rootShapes.forEach(t -> this.findPairs(pairs, t));
      return new CubePairMap(pairs.toArray(new CubePair[0]));
   }

   private void findPairs(List<CubePair> pairs, AbstractTblModelRenderer src) {
      AbstractTblModelRenderer dst = this.get(src.boxName);
      if (dst != null) {
         pairs.add(new CubePair(src, dst));
      }

      if (src.childModels != null) {
         src.childModels.forEach(t -> this.findPairs(pairs, t));
      }
   }

   public void resetDefaults() {
      this.rootShapes.forEach(AbstractTblModelRenderer::resetDefaults);
   }

   private static class CubePair {
      public final AbstractTblModelRenderer source;
      public final AbstractTblModelRenderer dest;

      public CubePair(AbstractTblModelRenderer source, AbstractTblModelRenderer dest) {
         this.source = source;
         this.dest = dest;
      }

      public void transferState() {
         this.dest.rotationPointX = this.source.rotationPointX;
         this.dest.rotationPointY = this.source.rotationPointY;
         this.dest.rotationPointZ = this.source.rotationPointZ;
         this.dest.rotateAngleX = this.source.rotateAngleX;
         this.dest.rotateAngleY = this.source.rotateAngleY;
         this.dest.rotateAngleZ = this.source.rotateAngleZ;
      }

      public void transferStateMirrored() {
         this.dest.rotationPointX = -this.source.rotationPointX;
         this.dest.rotationPointY = this.source.rotationPointY;
         this.dest.rotationPointZ = this.source.rotationPointZ;
         this.dest.rotateAngleX = this.source.rotateAngleX;
         this.dest.rotateAngleY = -this.source.rotateAngleY;
         this.dest.rotateAngleZ = -this.source.rotateAngleZ;
      }
   }

   public static class CubePairMap {
      private final CubePair[] pairs;

      private CubePairMap(CubePair[] pairs) {
         this.pairs = pairs;
      }

      public void transferState() {
         for (CubePair pair : this.pairs) {
            pair.transferState();
         }
      }

      public void transferStateMirrored() {
         for (CubePair pair : this.pairs) {
            pair.transferStateMirrored();
         }
      }
   }
}
