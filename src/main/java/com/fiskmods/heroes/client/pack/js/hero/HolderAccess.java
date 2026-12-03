package com.fiskmods.heroes.client.pack.js.hero;

import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.util.Phase;
import java.io.IOException;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import java.util.List;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Vector3f;

/** STUB(port): só os acessos dos recursos já portados. */
public class HolderAccess {
   public static void init(InitializableResource resource) {
      resource.init = true;
   }

   public static void load(LoadableResource resource, ResourceProvider manager) throws IOException {
      resource.load(manager);
   }

   public static void tick(TickableResource resource, LivingEntity entity, HeroIteration iter, int slot, Phase phase) {
      resource.tick(entity, iter, slot, phase);
   }

   public static <T> T get(ResourceHolder<T> resource) {
      return resource.value;
   }

   public static boolean isActive(AnimationHolder anim, Entity entity) {
      return anim.predicate == null || anim.predicate.test(entity);
   }

   public static float[] getData(AnimationHolder anim, Entity entity) {
      return anim.getData(entity);
   }

   public static void addDependant(AnimationHolder value) {
      value.dependants++;
   }

   public static BodyPart getAnchor(BeamConstlnHolder.Beam beam) {
      return beam.anchor;
   }

   public static Vector3f getOffset(BeamConstlnHolder.Beam beam, boolean fp) {
      return beam.getOffset(fp);
   }

   public static List<BeamConstlnHolder.Beam> getBeams(BeamConstlnHolder constln) {
      return constln.beams;
   }

   public static void setAnchor(BeamConstlnHolder.Beam beam, BodyPart part) {
      beam.anchor = part;
   }

   public static List<ShapeHolder.Line> getLines(ShapeHolder shape) {
      return shape.lines;
   }

   public static com.fiskmods.heroes.client.pack.js.mesh.MeshVertex apply(MeshHolder mesh, float x, float y, float width, float length) {
      return mesh.apply(new com.fiskmods.heroes.client.pack.js.mesh.MeshVertex(), x, y, width, length);
   }

   public static void loadData(MeshHolder mesh, net.minecraft.world.entity.Entity entity, float width, float length, com.fiskmods.heroes.client.pack.js.mesh.MeshResolution res) {
      mesh.loadData(com.fiskmods.heroes.pack.accessor.entity.JSEntity.wrap(entity), width, length, res);
   }

   public static void primeAndApply(WingAnimationHolder animation, Entity entity, com.fiskmods.heroes.client.WingPair pair) {
      animation.prime(entity).apply(pair);
   }
}
