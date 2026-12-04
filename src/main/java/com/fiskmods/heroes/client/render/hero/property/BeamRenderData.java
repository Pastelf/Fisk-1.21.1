package com.fiskmods.heroes.client.render.hero.property;

import com.fiskmods.heroes.client.pack.js.hero.BeamConstlnHolder;
import com.fiskmods.heroes.client.pack.json.beam.JsonBeam;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.pack.json.particles.JsonParticles;
import com.fiskmods.heroes.util.SHRenderHelper;
import java.util.Collections;
import java.util.List;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * Tudo o que o desenho de um feixe precisa: os feixes da constelação, a cor, o renderizador e a âncora.
 * Port: o Point3f virou o Vector3f do JOML.
 */
public class BeamRenderData {
   public static final BeamRenderData LIGHTNING_CAST = new BeamRenderData(
      firstPerson(-8.0F, 4.5F, -10.0F, new BeamConstlnHolder.Beam(-0.5F, 9.0F, 0.0F, 0.75F, 0.75F)),
      SHRenderHelper.getColorFromHex(14286847),
      BodyPart.RIGHT_ARM
   );
   public static final BeamRenderData ENERGY_DISCHARGE = new BeamRenderData(
      firstPerson(-2.5F, 0.0F, -7.0F, new BeamConstlnHolder.Beam(-0.5F, 19.0F, -12.0F, 1.5F, 1.5F)),
      SHRenderHelper.getColorFromHex(16711680),
      BodyPart.RIGHT_ARM
   );
   public static final BeamRenderData COLD_GUN = new BeamRenderData(
      firstPerson(-4.75F, 3.0F, -13.0F, new BeamConstlnHolder.Beam(-0.6F, 19.0F, -1.5F, 2.0F, 2.0F)),
      SHRenderHelper.getColorFromHex(5027327),
      BodyPart.RIGHT_ARM
   );
   public static final BeamRenderData ENERGY_BLAST = new BeamRenderData(
      firstPerson(-4.5F, 3.75F, -8.0F, new BeamConstlnHolder.Beam(-0.5F, 9.0F, 0.0F, 1.5F, 1.5F)), SHRenderHelper.getColorFromHex(16770940), BodyPart.RIGHT_ARM
   );
   public static final BeamRenderData REPULSOR = new BeamRenderData(
      firstPerson(-4.5F, 3.75F, -7.0F, new BeamConstlnHolder.Beam(-0.5F, 9.0F, 0.0F, 1.5F, 1.5F)), SHRenderHelper.getColorFromHex(16770940), BodyPart.RIGHT_ARM
   );
   private List<BeamConstlnHolder.Beam> beams;
   private Vec3 color;
   private JsonBeam type;
   private BodyPart anchor;
   private JsonParticles particles;
   boolean anchorBody;
   boolean hasAnchor = true;

   private static BeamConstlnHolder.Beam firstPerson(float x, float y, float z, BeamConstlnHolder.Beam beam) {
      beam.firstPerson = new Vector3f(x, y, z);
      return beam;
   }

   public BeamRenderData(List<BeamConstlnHolder.Beam> beams, Vec3 color, BodyPart anchor) {
      this.beams = beams;
      this.color = color;
      this.anchor = anchor;
   }

   public BeamRenderData(BeamConstlnHolder.Beam beam, Vec3 color, BodyPart anchor) {
      this(Collections.singletonList(beam), color, anchor);
   }

   public BeamRenderData(float width, float height, Vec3 color) {
      this(new BeamConstlnHolder.Beam(0.0F, 0.0F, 0.0F, width, height), color, BodyPart.HEAD);
   }

   public BeamRenderData(float size, Vec3 color) {
      this(size, size, color);
   }

   public BeamRenderData copy(
      List<BeamConstlnHolder.Beam> beams2, Vec3 color2, JsonBeam type2, BodyPart anchor2, boolean anchorBody2, boolean hasAnchor2, JsonParticles particles2
   ) {
      BeamRenderData data = new BeamRenderData(
         beams2 != null ? beams2 : this.beams, color2 != null ? color2 : this.color, anchor2 != null ? anchor2 : this.anchor
      );
      data.type = type2 != null ? type2 : this.type;
      data.particles = particles2 != null ? particles2 : this.particles;
      data.anchorBody = anchorBody2;
      data.hasAnchor = hasAnchor2;
      return data;
   }

   public List<BeamConstlnHolder.Beam> getBeams() {
      return this.beams;
   }

   public Vec3 getColor() {
      return this.color;
   }

   public JsonBeam getBeamType() {
      return this.type;
   }

   public JsonParticles getParticles() {
      return this.particles;
   }

   public BodyPart getAnchor() {
      return this.anchor;
   }

   public boolean hasAnchor() {
      return this.hasAnchor;
   }

   public boolean isBodyAnchored() {
      return this.anchorBody;
   }
}
